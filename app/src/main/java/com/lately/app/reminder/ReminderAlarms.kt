package com.lately.app.reminder

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.lately.app.LatelyApplication
import com.lately.app.MainActivity
import com.lately.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId

/** Sets one alarm per enabled reminder, for its next time. Each time one fires the next is set. */
object ReminderAlarms {
    const val ACTION_FIRE = "com.lately.app.REMINDER_FIRE"
    const val ACTION_SNOOZE = "com.lately.app.REMINDER_SNOOZE"
    const val EXTRA_ID = "reminderId"

    private fun pending(context: Context, id: String, action: String, flags: Int = 0): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java)
            .setAction(action)
            .setData(Uri.parse("lately://reminder/$id/$action"))
            .putExtra(EXTRA_ID, id)
        return PendingIntent.getBroadcast(
            context, id.hashCode(), intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT or flags
        )
    }

    fun canScheduleExact(context: Context): Boolean {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarms.canScheduleExactAlarms()
    }

    private fun setAt(context: Context, id: String, at: LocalDateTime, action: String = ACTION_FIRE) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val op = pending(context, id, action) ?: return
        if (canScheduleExact(context)) alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, op)
        else alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, op)
    }

    fun cancel(context: Context, id: String) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        pending(context, id, ACTION_FIRE)?.let { alarms.cancel(it) }
    }

    /** Sets the next alarm for one reminder (or cancels it when it is off). */
    fun schedule(context: Context, r: Reminder) {
        if (!r.enabled) { cancel(context, r.id); return }
        val next = r.nextFire(LocalDateTime.now()) ?: run { cancel(context, r.id); return }
        setAt(context, r.id, next)
    }

    fun rescheduleAll(context: Context) {
        val app = context.applicationContext as LatelyApplication
        ReminderStore(app.prefs).all().forEach { schedule(app, it) }
    }

    fun snooze(context: Context, id: String, minutes: Int) {
        setAt(context, id, LocalDateTime.now().plusMinutes(minutes.toLong()), ACTION_SNOOZE)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as LatelyApplication
        val store = ReminderStore(app.prefs)
        // The Snooze button on a notification: dismiss it and ring again later.
        if (intent.getBooleanExtra("fromButton", false)) {
            val id = intent.getStringExtra(ReminderAlarms.EXTRA_ID) ?: return
            (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(id.hashCode())
            ReminderAlarms.snooze(app, id, store.snoozeMinutes)
            return
        }
        when (intent.action) {
            ReminderAlarms.ACTION_FIRE, ReminderAlarms.ACTION_SNOOZE -> {
                val id = intent.getStringExtra(ReminderAlarms.EXTRA_ID) ?: return
                val reminder = store.all().firstOrNull { it.id == id }
                // Always line up the next one first, so a skipped or failed notification never breaks the chain.
                if (intent.action == ReminderAlarms.ACTION_FIRE && reminder != null) ReminderAlarms.schedule(app, reminder)
                if (reminder == null || !reminder.enabled) return
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val doneToday = store.skipWhenDone && app.repository.getTodayCheckIn() != null
                        if (!doneToday && !store.isQuiet(java.time.LocalTime.now())) notifyNow(app, store, reminder)
                    } finally {
                        pending.finish()
                    }
                }
            }

            // Alarms are lost on reboot, a clock change or an app update: set them all again.
            else -> ReminderAlarms.rescheduleAll(app)
        }
    }

    fun notifyNow(context: Context, store: ReminderStore, r: Reminder) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val sound = store.sound
        val channelId = "lately_rem_${sound.name.lowercase()}"
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createChannel(context, manager, channelId, sound)

        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozeIntent = PendingIntent.getBroadcast(
            context, r.id.hashCode() + 1,
            Intent(context, ReminderReceiver::class.java).setAction(ReminderAlarms.ACTION_SNOOZE)
                .setData(Uri.parse("lately://reminder/${r.id}/snooze-button"))
                .putExtra(ReminderAlarms.EXTRA_ID, r.id).putExtra("fromButton", true),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val lines = store.voice.lines
        val (title, body) = if (store.private) "Lately" to "Something is waiting for you."
        else lines[(java.time.LocalDate.now().dayOfYear + r.id.hashCode().and(0xFF) + java.time.LocalTime.now().hour).mod(lines.size)]

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_lately)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(open)
            .addAction(0, "Check in", open)
            .addAction(0, "Snooze ${store.snoozeMinutes} min", snoozeIntent)
            .setVisibility(if (store.private) NotificationCompat.VISIBILITY_SECRET else NotificationCompat.VISIBILITY_PRIVATE)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        manager.notify(r.id.hashCode(), notification)
    }

    private fun createChannel(context: Context, manager: NotificationManager, id: String, sound: ReminderSound) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        if (manager.getNotificationChannel(id) != null) return
        val importance = if (sound == ReminderSound.SILENT) NotificationManager.IMPORTANCE_LOW else NotificationManager.IMPORTANCE_DEFAULT
        val channel = NotificationChannel(id, "Reminders: ${sound.label}", importance).apply {
            description = "Gentle prompts to pause and check in"
            when {
                sound == ReminderSound.SILENT -> setSound(null, null)
                sound.rawName != null -> setSound(
                    Uri.parse("android.resource://${context.packageName}/raw/${sound.rawName}"),
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
                )
            }
        }
        manager.createNotificationChannel(channel)
    }
}
