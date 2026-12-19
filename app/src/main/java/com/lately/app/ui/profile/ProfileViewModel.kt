package com.lately.app.ui.profile

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.model.AreaDraft
import com.lately.app.reminder.ReminderScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(private val repository: LatelyRepository) : ViewModel() {

    val areas: StateFlow<List<LifeAreaEntity>> = repository.areasFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun updateName(name: String) {
        viewModelScope.launch { repository.updateName(name) }
    }

    fun setTheme(mode: String) {
        viewModelScope.launch { repository.setTheme(mode) }
    }

    fun setReminder(context: Context, period: String) {
        val appContext = context.applicationContext
        viewModelScope.launch {
            repository.setReminderPeriod(period)
            ReminderScheduler.scheduleReminder(appContext, period)
        }
    }

    fun addArea(draft: AreaDraft) {
        viewModelScope.launch { repository.addArea(draft) }
    }

    fun removeArea(id: String) {
        viewModelScope.launch { repository.removeArea(id) }
    }

    fun clearCheckIns() {
        viewModelScope.launch { repository.clearCheckIns() }
    }

    fun startOver(context: Context) {
        val appContext = context.applicationContext
        viewModelScope.launch {
            ReminderScheduler.scheduleReminder(appContext, "NONE")
            repository.resetEverything()
        }
    }
}
