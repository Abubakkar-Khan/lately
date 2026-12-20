package com.lately.app.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.lately.app.MainActivity
import com.lately.app.R
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class ReminderWorker(
    private val context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        showNotification(inputData.getBoolean(KEY_PRIVATE, false))
        return Result.success()
    }

    private fun showNotification(private: Boolean) {
        // Without the permission the system drops the notification anyway; skip the work.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val channelId = "lately_daily_reminders"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(
            NotificationChannel(channelId, "Daily Reflections", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "Gentle prompts to pause and check in"
            }
        )

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // A private notification says nothing about what the app is for.
        val title = if (private) "Lately" else "How are things lately?"
        val text = if (private) "Something is waiting for you." else "Take a minute to check in with yourself."
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_lately)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setVisibility(if (private) NotificationCompat.VISIBILITY_SECRET else NotificationCompat.VISIBILITY_PRIVATE)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        manager.notify(1001, notification)
    }

    companion object {
        const val KEY_PRIVATE = "private"
    }
}

object ReminderScheduler {
    private const val WORK_NAME = "lately_daily_reminder_work"

    /** The time of day a reminder fires, or null when reminders are off. */
    fun timeFor(period: String, custom: String): LocalTime? = when (period) {
        "MORNING" -> LocalTime.of(8, 30)
        "AFTERNOON" -> LocalTime.of(13, 30)
        "EVENING" -> LocalTime.of(20, 30)
        "CUSTOM" -> runCatching { LocalTime.parse(custom) }.getOrDefault(LocalTime.of(20, 30))
        else -> null
    }

    fun schedule(context: Context, period: String, customTime: String, privateText: Boolean) {
        val workManager = WorkManager.getInstance(context)
        val time = timeFor(period, customTime)
        if (time == null) {
            workManager.cancelUniqueWork(WORK_NAME)
            return
        }
        val now = LocalDateTime.now()
        var target = now.with(time)
        if (target.isBefore(now)) target = target.plusDays(1)

        val request = PeriodicWorkRequestBuilder<ReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(Duration.between(now, target).toMinutes(), TimeUnit.MINUTES)
            .setInputData(Data.Builder().putBoolean(ReminderWorker.KEY_PRIVATE, privateText).build())
            .build()
        workManager.enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
    }
}
