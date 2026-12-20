package com.lately.app.ui.checkin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.Mood
import com.lately.app.domain.MoodContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Steps: 0 is the mood, then one per area, then the note, then the saved screen.
 * A mood on its own is a complete check-in.
 */
data class CheckInState(
    val areas: List<LifeAreaEntity> = emptyList(),
    val scores: Map<String, Int> = emptyMap(),
    val note: String = "",
    val mood: Mood? = null,
    val strength: Int = 2,
    val contexts: Set<MoodContext> = emptySet(),
    val step: Int = 0,
    val loaded: Boolean = false,
    val saving: Boolean = false,
    /** How many check-ins exist after saving this one; drives the milestone line. */
    val total: Int = 0,
    /** False when this only updates a check-in that already existed today. */
    val isNewDay: Boolean = true
) {
    val firstAreaStep: Int get() = 1
    val noteStep: Int get() = areas.size + 1
    val doneStep: Int get() = areas.size + 2
    val isDone: Boolean get() = loaded && step >= doneStep
}

class CheckInViewModel(private val repository: LatelyRepository) : ViewModel() {

    private val _state = MutableStateFlow(CheckInState())
    val state: StateFlow<CheckInState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val areas = repository.getAreas()
            val scores = repository.getTodayScores()
            val existing = repository.getTodayCheckIn()
            _state.update {
                it.copy(
                    areas = areas,
                    scores = scores,
                    note = existing?.note.orEmpty(),
                    mood = Mood.fromKey(existing?.mood),
                    strength = existing?.moodStrength ?: 2,
                    contexts = MoodContext.parse(existing?.contexts.orEmpty()),
                    isNewDay = existing == null,
                    loaded = true
                )
            }
        }
    }

    /** Tapping the picked mood again clears it. */
    fun pickMood(mood: Mood) {
        _state.update { if (it.mood == mood) it.copy(mood = null, contexts = emptySet()) else it.copy(mood = mood) }
    }

    fun setStrength(level: Int) {
        _state.update { it.copy(strength = level.coerceIn(1, 3)) }
    }

    fun toggleContext(context: MoodContext) {
        _state.update { it.copy(contexts = if (context in it.contexts) it.contexts - context else it.contexts + context) }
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
            repository.saveCheckIn(
                scores = current.scores,
                note = current.note,
                mood = current.mood?.key,
                moodStrength = current.strength,
                contexts = current.contexts
            )
            val total = repository.totalCheckIns()
            _state.update { it.copy(saving = false, step = it.doneStep, total = total) }
        }
    }

    companion object {
        const val MAX_NOTE = 500
    }
}
