package com.lately.app.ui.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.model.JournalEntryEntity
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.Mood
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** The journal list and the detail page. */
class JournalViewModel(private val repository: LatelyRepository) : ViewModel() {
    /** Null until the first load, so the screen can tell "loading" from "empty". */
    val entries: StateFlow<List<JournalEntryEntity>?> = repository.journalFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun entry(id: Long): Flow<JournalEntryEntity?> = repository.journalEntryFlow(id)

    fun delete(id: Long) {
        viewModelScope.launch { repository.deleteJournalEntry(id) }
    }
}

data class ComposerState(
    val body: String = "",
    val prompt: String? = null,
    val mood: Mood? = null,
    val loaded: Boolean = false,
    val savedAt: Long = 0L // last time a draft was written, for the "saved" hint
)

/**
 * Writes an entry. It is saved as you type (after a short pause), so closing the page, or the
 * app, never loses words. A new entry stays a draft until you tap Save.
 */
class JournalComposerViewModel(
    private val repository: LatelyRepository,
    entryId: Long
) : ViewModel() {

    private val _state = MutableStateFlow(ComposerState(loaded = entryId == 0L))
    val state: StateFlow<ComposerState> = _state.asStateFlow()

    private var id = entryId
    private var created = System.currentTimeMillis()
    private var wasDraft = entryId == 0L
    private var date: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
    private var saveJob: Job? = null

    init {
        if (entryId != 0L) {
            viewModelScope.launch {
                repository.getJournalEntry(entryId)?.let { e ->
                    created = e.createdAt
                    wasDraft = e.isDraft
                    date = e.dateString
                    _state.update { it.copy(body = e.body, prompt = e.prompt, mood = Mood.fromKey(e.mood), loaded = true) }
                } ?: _state.update { it.copy(loaded = true) }
            }
        }
    }

    fun setBody(text: String) {
        _state.update { it.copy(body = text.take(MAX_BODY)) }
        scheduleSave()
    }

    fun setPrompt(prompt: String?) {
        _state.update { it.copy(prompt = prompt) }
        scheduleSave()
    }

    fun setMood(mood: Mood?) {
        _state.update { it.copy(mood = if (it.mood == mood) null else mood) }
        scheduleSave()
    }

    private fun scheduleSave() {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(700)
            persist(finished = false)
        }
    }

    private suspend fun persist(finished: Boolean) {
        val s = _state.value
        if (s.body.isBlank()) return
        id = repository.saveJournalEntry(
            JournalEntryEntity(
                id = id,
                dateString = date,
                createdAt = created,
                updatedAt = created,
                body = s.body.trim(),
                prompt = s.prompt,
                mood = s.mood?.key,
                isDraft = wasDraft && !finished
            )
        )
        if (finished) wasDraft = false
        _state.update { it.copy(savedAt = System.currentTimeMillis()) }
    }

    /** Tapping Save: the entry leaves draft status. [onDone] runs once it is stored. */
    fun finish(onDone: () -> Unit) {
        saveJob?.cancel()
        viewModelScope.launch {
            persist(finished = true)
            onDone()
        }
    }

    /** Leaving without Save: keep what was typed as a draft, and remove an empty new entry. */
    fun leave(onDone: () -> Unit) {
        saveJob?.cancel()
        viewModelScope.launch {
            if (_state.value.body.isBlank()) {
                if (id != 0L && wasDraft) repository.deleteJournalEntry(id)
            } else {
                persist(finished = false)
            }
            onDone()
        }
    }

    companion object {
        const val MAX_BODY = 5000
    }
}
