package com.lately.app.ui.memories

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.model.MemoryEntity
import com.lately.app.data.photo.PhotoStore
import com.lately.app.data.repository.LatelyRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The Memories grid and the detail page. */
class MemoriesViewModel(private val repository: LatelyRepository) : ViewModel() {
    val photos: PhotoStore get() = repository.photos

    /** Null until the first load, so the screen can tell "loading" from "empty". */
    val memories: StateFlow<List<MemoryEntity>?> = repository.memoriesFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun memory(id: Long): Flow<MemoryEntity?> = repository.memoryFlow(id)

    fun delete(id: Long) {
        viewModelScope.launch { repository.deleteMemory(id) }
    }
}

data class MemoryEditorState(
    val title: String = "",
    val note: String = "",
    val photoFile: String? = null,
    val loaded: Boolean = false,
    val working: Boolean = false,
    val photoFailed: Boolean = false
) {
    val canSave: Boolean get() = !working && (title.isNotBlank() || photoFile != null)
}

/**
 * Creates or edits a memory. A picked photo is copied into private storage at once so it can be
 * previewed; if the page is left without saving, that copy is removed again.
 */
class MemoryEditorViewModel(
    private val repository: LatelyRepository,
    private val memoryId: Long
) : ViewModel() {

    val photos: PhotoStore get() = repository.photos

    private val _state = MutableStateFlow(MemoryEditorState(loaded = memoryId == 0L))
    val state: StateFlow<MemoryEditorState> = _state.asStateFlow()

    private var originalFile: String? = null

    init {
        if (memoryId != 0L) {
            viewModelScope.launch {
                repository.getMemory(memoryId)?.let { m ->
                    originalFile = m.photoFile
                    _state.update { it.copy(title = m.title, note = m.note, photoFile = m.photoFile, loaded = true) }
                } ?: _state.update { it.copy(loaded = true) }
            }
        }
    }

    fun setTitle(v: String) = _state.update { it.copy(title = v.take(60)) }

    fun setNote(v: String) = _state.update { it.copy(note = v.take(1000)) }

    fun pickPhoto(resolver: ContentResolver, uri: Uri) {
        _state.update { it.copy(working = true, photoFailed = false) }
        viewModelScope.launch {
            val stored = repository.importPhoto(resolver, uri)
            val previous = _state.value.photoFile
            if (stored != null) {
                if (previous != null && previous != originalFile) repository.discardPhoto(previous)
                _state.update { it.copy(photoFile = stored, working = false) }
            } else {
                _state.update { it.copy(working = false, photoFailed = true) }
            }
        }
    }

    fun removePhoto() {
        val previous = _state.value.photoFile
        if (previous != null && previous != originalFile) repository.discardPhoto(previous)
        _state.update { it.copy(photoFile = null) }
    }

    fun save(onDone: () -> Unit) {
        val s = _state.value
        if (!s.canSave) return
        _state.update { it.copy(working = true) }
        viewModelScope.launch {
            repository.saveMemory(memoryId, s.title, s.note, s.photoFile)
            originalFile = s.photoFile
            onDone()
        }
    }

    /** Leaving without saving: drop a photo that was never attached. */
    fun discard(onDone: () -> Unit) {
        val current = _state.value.photoFile
        if (current != null && current != originalFile) repository.discardPhoto(current)
        onDone()
    }
}
