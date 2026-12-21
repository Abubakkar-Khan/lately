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

    /**
     * Sets one alarm. A loud alarm uses setAlarmClock: the system treats it like a real alarm clock, so it
     * fires on the minute even in Doze and without any special permission. Other reminders use an exact
     * alarm when allowed; a full-screen one falls back to setAlarmClock so it is never late.
     */
    private fun setAt(context: Context, id: String, at: LocalDateTime, style: ReminderStyle, action: String = ACTION_FIRE) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val millis = at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val op = pending(context, id, action) ?: return
        val show = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        when {
            style == ReminderStyle.ALARM -> alarms.setAlarmClock(AlarmManager.AlarmClockInfo(millis, show), op)
            canScheduleExact(context) -> alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, op)
            style == ReminderStyle.FULLSCREEN -> alarms.setAlarmClock(AlarmManager.AlarmClockInfo(millis, show), op)
            else -> alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, op)
        }
    }

    fun cancel(context: Context, id: String) {
        val alarms = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        pending(context, id, ACTION_FIRE)?.let { alarms.cancel(it) }
    }

    /** Sets the next alarm for one reminder (or cancels it when it is off). */
    fun schedule(context: Context, r: Reminder) {
        if (!r.enabled) { cancel(context, r.id); return }
        val next = r.nextFire(LocalDateTime.now()) ?: run { cancel(context, r.id); return }
        setAt(context, r.id, next, r.style)
    }

    fun rescheduleAll(context: Context) {
        val app = context.applicationContext as LatelyApplication
        ReminderStore(app.prefs).all().forEach { schedule(app, it) }
    }

    fun snooze(context: Context, id: String, minutes: Int) {
        val style = ReminderStore((context.applicationContext as LatelyApplication).prefs).all().firstOrNull { it.id == id }?.style
            ?: ReminderStyle.NOTIFICATION
        setAt(context, id, LocalDateTime.now().plusMinutes(minutes.toLong()), style, ACTION_SNOOZE)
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
                        // A loud alarm is deliberate, so it ignores quiet hours and "already checked in".
                        val isAlarm = reminder.style == ReminderStyle.ALARM
                        val doneToday = reminder.kind == ReminderKind.CHECKIN && !isAlarm && store.skipWhenDone &&
                            app.repository.getTodayCheckIn() != null
                        val quiet = !isAlarm && store.isQuiet(java.time.LocalTime.now())
                        if (!doneToday && !quiet) notifyNow(app, store, reminder)
                    } finally {
                        pending.finish()
                    }
                }
            }

            // Alarms are lost on reboot, a clock change or an app update: set them all again.
            else -> ReminderAlarms.rescheduleAll(app)
        }
    }

    /** Shows the reminder the way it was set up: a notification, a full-screen takeover, or a loud alarm. */
    fun notifyNow(context: Context, store: ReminderStore, r: Reminder) {
        val loud = r.style == ReminderStyle.ALARM
        // A loud alarm always takes over the screen. A full-screen reminder only does when you are using the
        // phone; with the screen off it stays a quiet notification, so it never wakes you.
        val screenOn = (context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager).isInteractive
        val full = loud || (r.style == ReminderStyle.FULLSCREEN && screenOn)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return

        val sound = store.sound
        val channelId = when {
            loud -> "lately_alarm"
            full -> "lately_full_${sound.name.lowercase()}"
            else -> "lately_rem_${sound.name.lowercase()}"
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createChannel(context, manager, channelId, sound, full, loud)

        val lines = store.voice.lines
        val (title, body) = when {
            r.kind == ReminderKind.WELLBEING -> r.label.ifBlank { "Take a moment" } to r.message.ifBlank { "Pause for a breath." }
            store.private && !full -> "Lately" to "Something is waiting for you."
            else -> lines[(java.time.LocalDate.now().dayOfYear + r.id.hashCode().and(0xFF) + java.time.LocalTime.now().hour).mod(lines.size)]
        }
        val eyesClosed = r.kind == ReminderKind.WELLBEING && r.label.contains("eyes", ignoreCase = true)

        val open = PendingIntent.getActivity(
            context, 0,
            Intent(context, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val fullIntent = PendingIntent.getActivity(
            context, r.id.hashCode() + 7, AlarmActivity.intent(context, r.id, title, body, loud, eyesClosed),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getActivity(
            context, r.id.hashCode() + 9, AlarmActivity.intent(context, r.id, title, body, loud, eyesClosed).putExtra(AlarmActivity.EXTRA_STOP, true),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snoozeIntent = PendingIntent.getBroadcast(
            context, r.id.hashCode() + 1,
            Intent(context, ReminderReceiver::class.java).setAction(ReminderAlarms.ACTION_SNOOZE)
                .setData(Uri.parse("lately://reminder/${r.id}/snooze-button"))
                .putExtra(ReminderAlarms.EXTRA_ID, r.id).putExtra("fromButton", true),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_stat_lately)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setVisibility(if (store.private && !full) NotificationCompat.VISIBILITY_SECRET else NotificationCompat.VISIBILITY_PUBLIC)
            .addAction(0, "Snooze ${store.snoozeMinutes} min", snoozeIntent)
        if (full) {
            builder
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setFullScreenIntent(fullIntent, true)
                .setContentIntent(fullIntent)
                .setAutoCancel(!loud)
                .setOngoing(loud)
                .setTimeoutAfter(10 * 60 * 1000L)
                .addAction(0, if (loud) "Stop" else "Open", if (loud) stopIntent else fullIntent)
        } else {
            builder
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(open)
                .addAction(0, "Check in", open)
        }
        manager.notify(r.id.hashCode(), builder.build())
        // While you are using the phone, Android turns a full-screen notification into a small banner. With
        // "Display over other apps" allowed, open the full screen directly so it always takes over.
        if (full && android.provider.Settings.canDrawOverlays(context)) {
            runCatching { context.startActivity(AlarmActivity.intent(context, r.id, title, body, loud, eyesClosed)) }
        }
    }

    private fun createChannel(context: Context, manager: NotificationManager, id: String, sound: ReminderSound, full: Boolean, loud: Boolean) {
        if (manager.getNotificationChannel(id) != null) return
        val importance = when {
            full -> NotificationManager.IMPORTANCE_HIGH
            sound == ReminderSound.SILENT -> NotificationManager.IMPORTANCE_LOW
            else -> NotificationManager.IMPORTANCE_DEFAULT
        }
        val name = when { loud -> "Loud alarms"; full -> "Full-screen reminders: ${sound.label}"; else -> "Reminders: ${sound.label}" }
        val channel = NotificationChannel(id, name, importance).apply {
            description = if (full) "Reminders that take over the screen" else "Gentle prompts to pause and check in"
            if (full) lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
            when {
                loud -> {
                    setSound(
                        Uri.parse("android.resource://${context.packageName}/${com.lately.app.R.raw.alarm_loud}"),
                        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
                    )
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 700, 350, 700, 350, 700)
                }
                sound == ReminderSound.SILENT -> setSound(null, null)
                sound.raw != null -> setSound(
                    Uri.parse("android.resource://${context.packageName}/${sound.raw}"),
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build()
                )
            }
        }
        manager.createNotificationChannel(channel)
    }
}