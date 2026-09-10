package com.lately.app.ui.lately

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.model.GoalEntity
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.model.CategoryWeeklyData
import com.lately.app.domain.model.FlowerState
import com.lately.app.domain.model.LatelyInsights
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TimeRangeOption {
    THIS_WEEK,
    THIS_MONTH
}

class LatelyViewModel(private val repository: LatelyRepository) : ViewModel() {

    private val _selectedTimeRange = MutableStateFlow(TimeRangeOption.THIS_WEEK)
    val selectedTimeRange: StateFlow<TimeRangeOption> = _selectedTimeRange.asStateFlow()

    private val _flowerState = MutableStateFlow(
        FlowerState(emptyList(), "😊", "Your life, lately.", "This week", false)
    )
    val flowerState: StateFlow<FlowerState> = _flowerState.asStateFlow()

    val insights: StateFlow<LatelyInsights> = repository.getLatelyInsights()
        .stateIn(viewModelScope, SharingStarted.Eagerly, LatelyInsights())

    private val _selectedCategoryData = MutableStateFlow<CategoryWeeklyData?>(null)
    val selectedCategoryData: StateFlow<CategoryWeeklyData?> = _selectedCategoryData.asStateFlow()

    init {
        loadFlowerData()
    }

    fun setTimeRange(range: TimeRangeOption) {
        _selectedTimeRange.value = range
        loadFlowerData()
    }

    private fun loadFlowerData() {
        val days = if (_selectedTimeRange.value == TimeRangeOption.THIS_WEEK) 7 else 30
        viewModelScope.launch {
            repository.getHistoricalFlowerStateFlow(days).collect { state ->
                _flowerState.value = state
            }
        }
    }

    fun selectCategory(areaId: String) {
        viewModelScope.launch {
            repository.getWeeklyDataForArea(areaId).collect { data ->
                _selectedCategoryData.value = data
            }
        }
    }

    fun dismissCategoryDetail() {
        _selectedCategoryData.value = null
    }

    fun toggleGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.toggleGoal(goal)
            selectCategory(goal.areaId)
        }
    }
}
