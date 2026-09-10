package com.lately.app.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.reminder.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: LatelyRepository) : ViewModel() {

    val user: StateFlow<UserEntity?> = repository.getUserFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val allAreas: StateFlow<List<LifeAreaEntity>> = repository.getAllAreasFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun updateName(newName: String) {
        viewModelScope.launch {
            repository.saveUserName(newName)
        }
    }

    fun toggleArea(areaId: String, currentSelected: Boolean) {
        viewModelScope.launch {
            repository.updateAreaSelection(areaId, !currentSelected)
        }
    }

    fun setReminderPeriod(context: Context, period: String) {
        viewModelScope.launch {
            repository.setReminderPeriod(period)
            ReminderScheduler.scheduleReminder(context, period)
            _statusMessage.value = if (period == "NONE") "Reminders turned off" else "Reminder set for $period"
        }
    }

    fun loadSampleWeek() {
        viewModelScope.launch {
            repository.loadSampleWeek()
            _statusMessage.value = "Sample week loaded! Check Today and Lately tabs."
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAll()
            _statusMessage.value = "All check-ins cleared."
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
