package com.lately.app

import android.app.Application
import kotlinx.coroutines.launch
import com.lately.app.data.local.LatelyDatabase
import com.lately.app.data.repository.LatelyRepository

class LatelyApplication : Application() {

    lateinit var database: LatelyDatabase
        private set

    lateinit var repository: LatelyRepository
        private set

    lateinit var prefs: com.lately.app.data.AppPrefs
        private set

    lateinit var game: com.lately.app.data.GameEngine
        private set

    override fun onCreate() {
        super.onCreate()
        // Memories were removed; delete any photos they left behind.
        java.io.File(filesDir, "memories").deleteRecursively()
        prefs = com.lately.app.data.AppPrefs(this)
        database = LatelyDatabase.getInstance(this)
        repository = LatelyRepository(database)
        repository.onCheckInSaved = { com.lately.app.widget.QuickMoodWidget.refreshAll(this) }
        game = com.lately.app.data.GameEngine(
            repository, prefs, kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.Default)
        )
        // Older versions used WorkManager for the single daily reminder; alarms replace it.
        androidx.work.WorkManager.getInstance(this).cancelUniqueWork("lately_daily_reminder_work")
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            val store = com.lately.app.reminder.ReminderStore(prefs)
            if (store.all().isEmpty() && !prefs.bool("remMigrated", false)) {
                val user = database.userDao().getUser()
                val time = user?.let { com.lately.app.reminder.ReminderScheduler.timeFor(it.reminderPeriod, it.reminderTime) }
                if (time != null) store.upsert(com.lately.app.reminder.Reminder(id = "main", label = "Daily check-in", time = time))
                prefs.set("remMigrated", true)
            }
            com.lately.app.reminder.ReminderAlarms.rescheduleAll(this@LatelyApplication)
        }
    }
}
