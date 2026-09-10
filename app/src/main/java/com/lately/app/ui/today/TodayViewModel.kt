package com.lately.app.ui.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.model.UserEntity
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.model.CategoryWeeklyData
import com.lately.app.domain.model.FlowerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalTime

class TodayViewModel(private val repository: LatelyRepository) : ViewModel() {

    val user: StateFlow<UserEntity?> = repository.getUserFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val flowerState: StateFlow<FlowerState> = repository.getTodayFlowerStateFlow()
        .stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            FlowerState(emptyList(), "😊", "How are things lately?", "Pause and check in.", false)
        )

    val streakDays: StateFlow<Int> = repository.getStreakDaysThisWeek()
        .stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _selectedCategoryData = MutableStateFlow<CategoryWeeklyData?>(null)
    val selectedCategoryData: StateFlow<CategoryWeeklyData?> = _selectedCategoryData.asStateFlow()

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

    fun toggleGoal(goal: com.lately.app.data.model.GoalEntity) {
        viewModelScope.launch {
            repository.toggleGoal(goal)
            // Refresh category detail
            selectCategory(goal.areaId)
        }
    }

    fun getGreeting(userName: String): String {
        val hour = LocalTime.now().hour
        val timeGreeting = when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
        return "$timeGreeting, $userName ☀️"
    }
}
