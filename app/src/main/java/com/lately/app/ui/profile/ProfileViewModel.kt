package com.lately.app.ui.profile

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.model.AreaDraft
import com.lately.app.reminder.ReminderScheduler
import com.lately.app.ui.theme.Accessory
import com.lately.app.ui.theme.FaceColor
import com.lately.app.ui.theme.FaceStyle
import com.lately.app.ui.theme.FillStyle
import com.lately.app.ui.theme.PetalShape
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileViewModel(private val repository: LatelyRepository) : ViewModel() {

    val areas: StateFlow<List<LifeAreaEntity>> = repository.areasFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _exportResult = MutableStateFlow<Boolean?>(null)
    /** null: nothing yet, true: saved, false: failed. */
    val exportResult: StateFlow<Boolean?> = _exportResult.asStateFlow()

    private fun update(change: (UserEntity) -> UserEntity) {
        viewModelScope.launch { repository.updateUser(change) }
    }

    fun updateName(name: String) = update { it.copy(name = com.lately.app.domain.NameValidator.normalize(name)) }

    fun setTheme(mode: String) = update { it.copy(themeMode = mode) }

    fun setTextScale(scale: Float) = update { it.copy(textScale = scale) }

    fun setReduceMotion(on: Boolean) = update { it.copy(reduceMotion = on) }

    fun setHaptics(on: Boolean) = update { it.copy(haptics = on) }

    fun setPetalShape(v: PetalShape) = update { it.copy(petalShape = v.name) }

    fun setFaceStyle(v: FaceStyle) = update { it.copy(faceStyle = v.name) }

    fun setAccessory(v: Accessory) = update { it.copy(accessory = v.name) }

    fun setFaceColor(v: FaceColor) = update { it.copy(faceColor = v.name) }

    fun setFillStyle(v: FillStyle) = update { it.copy(fillStyle = v.name) }

    /** Changes the reminder and reschedules it. [time] only matters for the CUSTOM period. */
    fun setReminder(context: Context, user: UserEntity, period: String, time: String = user.reminderTime) {
        val appContext = context.applicationContext
        viewModelScope.launch {
            repository.updateUser { it.copy(reminderPeriod = period, reminderTime = time) }
            ReminderScheduler.schedule(appContext, period, time, user.privateNotifications)
        }
    }

    fun setPrivateNotifications(context: Context, user: UserEntity, on: Boolean) {
        val appContext = context.applicationContext
        viewModelScope.launch {
            repository.updateUser { it.copy(privateNotifications = on) }
            ReminderScheduler.schedule(appContext, user.reminderPeriod, user.reminderTime, on)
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

    fun clearJournal() {
        viewModelScope.launch { repository.clearJournal() }
    }

    fun startOver(context: Context) {
        val appContext = context.applicationContext
        viewModelScope.launch {
            ReminderScheduler.schedule(appContext, "NONE", "", false)
            repository.resetEverything()
        }
    }

    /** Writes everything as JSON to a file the person chose. */
    fun export(resolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val json = repository.exportJson()
                    resolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) } != null
                }.getOrDefault(false)
            }
            _exportResult.value = ok
        }
    }

    fun clearExportResult() {
        _exportResult.value = null
    }
}
