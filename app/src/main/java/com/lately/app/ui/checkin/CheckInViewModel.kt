package com.lately.app.ui.checkin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.repository.LatelyRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class CheckInStep {
    object OverallMood : CheckInStep()
    data class AreaFeeling(val index: Int) : CheckInStep()
    object OptionalNote : CheckInStep()
    object Complete : CheckInStep()
}

class CheckInViewModel(private val repository: LatelyRepository) : ViewModel() {

    val selectedAreas: StateFlow<List<LifeAreaEntity>> = repository.getSelectedAreasFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _currentStep = MutableStateFlow<CheckInStep>(CheckInStep.OverallMood)
    val currentStep: StateFlow<CheckInStep> = _currentStep.asStateFlow()

    private val _overallMood = MutableStateFlow<Int?>(null)
    val overallMood: StateFlow<Int?> = _overallMood.asStateFlow()

    private val _areaFeelings = MutableStateFlow<Map<String, Int>>(emptyMap())
    val areaFeelings: StateFlow<Map<String, Int>> = _areaFeelings.asStateFlow()

    private val _noteText = MutableStateFlow("")
    val noteText: StateFlow<String> = _noteText.asStateFlow()

    fun selectOverallMood(mood: Int) {
        _overallMood.value = mood
        // Transition to first area or note
        val areas = selectedAreas.value
        if (areas.isNotEmpty()) {
            _currentStep.value = CheckInStep.AreaFeeling(0)
        } else {
            _currentStep.value = CheckInStep.OptionalNote
        }
    }

    fun selectAreaFeeling(areaId: String, feeling: Int) {
        _areaFeelings.value = _areaFeelings.value + (areaId to feeling)
        nextAreaStep()
    }

    fun skipCurrentArea() {
        nextAreaStep()
    }

    private fun nextAreaStep() {
        val current = _currentStep.value
        if (current is CheckInStep.AreaFeeling) {
            val nextIndex = current.index + 1
            if (nextIndex < selectedAreas.value.size) {
                _currentStep.value = CheckInStep.AreaFeeling(nextIndex)
            } else {
                _currentStep.value = CheckInStep.OptionalNote
            }
        }
    }

    fun updateNote(note: String) {
        _noteText.value = note
    }

    fun completeCheckIn() {
        viewModelScope.launch {
            val mood = _overallMood.value ?: 3
            repository.saveCheckIn(
                overallMood = mood,
                areaFeelings = _areaFeelings.value,
                note = _noteText.value
            )
            _currentStep.value = CheckInStep.Complete
        }
    }
}
