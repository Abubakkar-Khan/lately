package com.lately.app.ui.checkin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.repository.LatelyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CheckInState(
    val areas: List<LifeAreaEntity> = emptyList(),
    val scores: Map<String, Int> = emptyMap(),
    val note: String = "",
    val step: Int = 0,
    val loaded: Boolean = false,
    val saving: Boolean = false
) {
    /** Steps: one per area, then the note, then the saved screen. */
    val noteStep: Int get() = areas.size
    val doneStep: Int get() = areas.size + 1
    val isDone: Boolean get() = loaded && step >= doneStep
}

class CheckInViewModel(private val repository: LatelyRepository) : ViewModel() {

    private val _state = MutableStateFlow(CheckInState())
    val state: StateFlow<CheckInState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val areas = repository.getAreas()
            val scores = repository.getTodayScores()
            val note = repository.getTodayNote()
            _state.update { it.copy(areas = areas, scores = scores, note = note, loaded = true) }
        }
    }

    fun setScore(areaId: String, score: Int) {
        _state.update { it.copy(scores = it.scores + (areaId to score)) }
    }

    fun setNote(note: String) {
        _state.update { it.copy(note = note.take(MAX_NOTE)) }
    }

    fun next() {
        _state.update { if (it.step < it.noteStep) it.copy(step = it.step + 1) else it }
    }

    /** Returns false when there is nowhere to go back to. */
    fun back(): Boolean {
        val current = _state.value
        if (current.step == 0 || current.isDone) return false
        _state.update { it.copy(step = it.step - 1) }
        return true
    }

    fun save() {
        val current = _state.value
        if (current.saving) return
        _state.update { it.copy(saving = true) }
        viewModelScope.launch {
            repository.saveCheckIn(current.scores, current.note)
            _state.update { it.copy(saving = false, step = it.doneStep) }
        }
    }

    companion object {
        const val MAX_NOTE = 500
    }
}
