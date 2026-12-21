package com.lately.app.ui.profile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.lately.app.data.model.UserEntity
import com.lately.app.reminder.Reminder
import com.lately.app.reminder.AlarmActivity
import com.lately.app.reminder.ReminderKind
import com.lately.app.reminder.ReminderStyle
import com.lately.app.reminder.WellbeingTemplates
import com.lately.app.reminder.ReminderAlarms
import com.lately.app.reminder.ReminderReceiver
import com.lately.app.reminder.ReminderSound
import com.lately.app.reminder.ReminderStore
import com.lately.app.reminder.ReminderVoice
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.ChoicePill
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelySwitch
import com.lately.app.ui.components.LatelyTextField
import com.lately.app.ui.components.SettingRow
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.Lately
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import java.util.UUID

private val Clock = DateTimeFormatter.ofPattern("h:mm a")

/** Short text for a reminder: "8:30 AM, every day" or "9:00 AM to 9:00 PM, every 2 hours, weekdays". */
fun reminderLine(r: Reminder): String {
    val when_ = if (r.everyHours > 0) "${r.time.format(Clock)} to ${r.until.format(Clock)}, every ${if (r.everyHours == 1) "hour" else "${r.everyHours} hours"}"
    else r.time.format(Clock)
    val days = when {
        r.days.size == 7 -> "every day"
        r.days == setOf(1, 2, 3, 4, 5) -> "weekdays"
        r.days == setOf(6, 7) -> "weekends"
        r.days.isEmpty() -> "never"
        else -> r.days.sorted().joinToString(" ") { DayOfWeek.of(it).getDisplayName(TextStyle.SHORT, Locale.getDefault()) }
    }
    return "$when_, $days"
}

fun reminderSummary(prefs: com.lately.app.data.AppPrefs?): String {
    val active = prefs?.let { ReminderStore(it).all().count { r -> r.enabled } } ?: 0
    return when (active) {
        0 -> "Off"
        1 -> "1 reminder"
        else -> "$active reminders"
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RemindersScreen(user: UserEntity, onPrivate: (Boolean) -> Unit) {
    val palette = Lately.palette
    val context = LocalContext.current
    val prefs = com.lately.app.data.LocalAppPrefs.current ?: return
    val store = remember(prefs) { ReminderStore(prefs) }
    val reminders = store.all() // reads state, so this recomposes when the list changes
    var editing by remember { mutableStateOf<Reminder?>(null) }
    var pickQuiet by remember { mutableStateOf<String?>(null) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

    fun askNotifications() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) permission.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    fun save(r: Reminder) {
        store.upsert(r)
        ReminderAlarms.schedule(context, r)
        askNotifications()
    }

    fun delete(r: Reminder) {
        store.remove(r.id)
        ReminderAlarms.cancel(context, r.id)
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(
            "Set as many nudges as feel good: a morning hello, an evening wind-down, or a gentle ping every few hours.",
            style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
        )

        if (reminders.isEmpty()) {
            LatelyCard {
                Text("No reminders yet. Pick a quick one below, or make your own.", style = MaterialTheme.typography.bodyLarge)
            }
        }
        reminders.forEach { r ->
            ReminderCard(r, onToggle = { save(r.copy(enabled = it)) }, onEdit = { editing = r })
        }

        Text("Quick add", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoicePill("Morning hello", false, { save(Reminder(UUID.randomUUID().toString(), "Morning hello", LocalTime.of(8, 30))) })
            ChoicePill("Midday pause", false, { save(Reminder(UUID.randomUUID().toString(), "Midday pause", LocalTime.of(13, 30))) })
            ChoicePill("Evening wind-down", false, { save(Reminder(UUID.randomUUID().toString(), "Evening wind-down", LocalTime.of(20, 30))) })
            ChoicePill("Every 2 hours", false, {
                save(Reminder(UUID.randomUUID().toString(), "Every 2 hours", LocalTime.of(9, 0), everyHours = 2, until = LocalTime.of(21, 0)))
            })
        }
        Text("Wellbeing breaks", style = MaterialTheme.typography.titleMedium)
        Text(
            "Short pauses with your own words. Pick how loudly they arrive: a notification, the whole screen, or a loud alarm.",
            style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WellbeingTemplates.forEach { w ->
                ChoicePill(w.label, false, {
                    editing = Reminder(
                        UUID.randomUUID().toString(), w.label, LocalTime.now().plusHours(1).withMinute(0).withSecond(0).withNano(0),
                        kind = ReminderKind.WELLBEING, message = w.message, style = ReminderStyle.FULLSCREEN
                    )
                })
            }
        }
        LatelyButton(
            "Make a reminder", onClick = { editing = Reminder(UUID.randomUUID().toString(), "", LocalTime.of(20, 0), enabled = true) },
            glyph = "plus", modifier = Modifier.fillMaxWidth()
        )

        Text("Voice", style = MaterialTheme.typography.titleMedium)
        Text("How Blossom talks in the notification.", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ReminderVoice.entries.forEach { ChoicePill(it.label, store.voice == it, { prefs.set(ReminderStore.VOICE, it.name) }) }
        }

        Text("Sound", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ReminderSound.entries.forEach {
                ChoicePill(it.label, store.sound == it, {
                    prefs.set(ReminderStore.SOUND, it.name)
                    playSound(context, it)
                })
            }
        }
        Text(
            "Changing the sound applies to new notifications. If the phone keeps the old one, clear Lately's notification settings once.",
            style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
        )

        Text("Snooze", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 10, 15, 30, 60).forEach {
                ChoicePill("$it min", store.snoozeMinutes == it, { prefs.set(ReminderStore.SNOOZE, it) })
            }
        }

        SettingRow(
            "Skip if I already checked in",
            subtitle = "No nudge on a day you have done today's check-in",
            glyph = "today",
            trailing = { LatelySwitch(store.skipWhenDone, { prefs.set(ReminderStore.SKIP_DONE, it) }, "Skip if already checked in") }
        )
        SettingRow(
            "Quiet hours",
            subtitle = if (store.quietOn) "Silent from ${store.quietStart.format(Clock)} to ${store.quietEnd.format(Clock)}" else "Off",
            glyph = "moon",
            trailing = { LatelySwitch(store.quietOn, { prefs.set(ReminderStore.QUIET_ON, it) }, "Quiet hours") }
        )
        if (store.quietOn) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoicePill("From ${store.quietStart.format(Clock)}", false, { pickQuiet = ReminderStore.QUIET_START })
                ChoicePill("Until ${store.quietEnd.format(Clock)}", false, { pickQuiet = ReminderStore.QUIET_END })
            }
        }
        SettingRow(
            "Private notifications",
            subtitle = "Say only \"Something is waiting for you\"",
            glyph = "shield",
            trailing = { LatelySwitch(store.private, onPrivate, "Private notifications") }
        )
        if (!ReminderAlarms.canScheduleExact(context)) {
            SettingRow(
                "Allow exact times",
                subtitle = "Without this, reminders can arrive a few minutes late",
                glyph = "bell",
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        context.startActivity(
                            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        )
                    }
                }
            )
        }
        if (Build.VERSION.SDK_INT >= 34 &&
            !(context.getSystemService(android.content.Context.NOTIFICATION_SERVICE) as android.app.NotificationManager).canUseFullScreenIntent()
        ) {
            SettingRow(
                "Allow full-screen reminders",
                subtitle = "Without this, full-screen reminders and loud alarms only show as a notification on a locked phone",
                glyph = "bell",
                onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:${context.packageName}"))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            )
        }
        LatelyButton(
            "Preview full screen", onClick = {
                context.startActivity(AlarmActivity.intent(context, "preview", "Close your eyes", "Close your eyes for twenty seconds. Let your face soften.", loud = false, eyesClosed = true))
            },
            style = ButtonStyle.Soft, glyph = "heart", modifier = Modifier.fillMaxWidth()
        )
        LatelyButton(
            "Preview loud alarm", onClick = {
                context.startActivity(AlarmActivity.intent(context, "preview", "Time to get up", "This is how a loud alarm looks. It rings until you press a button.", loud = true, eyesClosed = false))
            },
            style = ButtonStyle.Soft, glyph = "pulse", modifier = Modifier.fillMaxWidth()
        )
        LatelyButton(
            "Send me a test", onClick = {
                askNotifications()
                ReminderReceiver().notifyNow(context, store, Reminder("preview", "Preview", LocalTime.now()))
            },
            style = ButtonStyle.Soft, glyph = "bell", modifier = Modifier.fillMaxWidth()
        )
    }

    editing?.let { r ->
        ReminderEditor(
            initial = r,
            isNew = reminders.none { it.id == r.id },
            onDismiss = { editing = null },
            onSave = { save(it); editing = null },
            onDelete = { delete(r); editing = null }
        )
    }
    pickQuiet?.let { key ->
        val current = if (key == ReminderStore.QUIET_START) store.quietStart else store.quietEnd
        TimeDialog(current, onDismiss = { pickQuiet = null }, onConfirm = { prefs.set(key, it.toString()); pickQuiet = null })
    }
}

@Composable
private fun ReminderCard(r: Reminder, onToggle: (Boolean) -> Unit, onEdit: () -> Unit) {
    SettingRow(
        title = r.label.ifBlank { "Reminder" },
        subtitle = reminderLine(r) + if (r.style != ReminderStyle.NOTIFICATION) ", " + r.style.label.lowercase() else "",
        glyph = if (r.style == ReminderStyle.ALARM) "bell" else if (r.kind == ReminderKind.WELLBEING) "heart" else if (r.everyHours > 0) "pulse" else "bell",
        onClick = onEdit,
        trailing = { LatelySwitch(r.enabled, onToggle, "${r.label} on or off") }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReminderEditor(
    initial: Reminder,
    isNew: Boolean,
    onDismiss: () -> Unit,
    onSave: (Reminder) -> Unit,
    onDelete: () -> Unit
) {
    val palette = Lately.palette
    var label by remember { mutableStateOf(initial.label) }
    var time by remember { mutableStateOf(initial.time) }
    var until by remember { mutableStateOf(initial.until) }
    var every by remember { mutableStateOf(initial.everyHours) }
    var days by remember { mutableStateOf(initial.days) }
    var kind by remember { mutableStateOf(initial.kind) }
    var message by remember { mutableStateOf(initial.message) }
    var style by remember { mutableStateOf(initial.style) }
    var picking by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .background(palette.surface, CardShape)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(if (isNew) "New reminder" else "Edit reminder", style = MaterialTheme.typography.headlineSmall)
            LatelyTextField(value = label, onValueChange = { label = it.take(24) }, placeholder = "Name it, like Morning hello")

            Text("What for", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoicePill("Check-in nudge", kind == ReminderKind.CHECKIN, { kind = ReminderKind.CHECKIN })
                ChoicePill("Wellbeing break", kind == ReminderKind.WELLBEING, { kind = ReminderKind.WELLBEING })
            }
            if (kind == ReminderKind.WELLBEING) {
                LatelyTextField(value = message, onValueChange = { message = it.take(120) }, placeholder = "Your words, like: Close your eyes for 20 seconds")
            }

            Text("How it arrives", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ReminderStyle.entries.forEach { ChoicePill(it.label, style == it, { style = it }) }
            }
            Text(style.hint, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)

            Text("How often", style = MaterialTheme.typography.titleMedium)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ChoicePill("Once a day", every == 0, { every = 0 })
                listOf(1, 2, 3, 4, 6).forEach { ChoicePill("Every ${if (it == 1) "hour" else "$it hours"}", every == it, { every = it }) }
            }

            Text(if (every == 0) "At" else "Starting at", style = MaterialTheme.typography.titleMedium)
            ChoicePill(time.format(Clock), false, { picking = "start" })
            if (every > 0) {
                Text("Until", style = MaterialTheme.typography.titleMedium)
                ChoicePill(until.format(Clock), false, { picking = "end" })
            }

            Text("Days", style = MaterialTheme.typography.titleMedium)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                (1..7).forEach { d ->
                    val on = d in days
                    Box(
                        Modifier
                            .size(40.dp)
                            .semantics { selected = on; contentDescription = DayOfWeek.of(d).getDisplayName(TextStyle.FULL, Locale.getDefault()) }
                            .bouncy(role = Role.Checkbox, pressScale = 0.9f) { days = if (on) days - d else days + d }
                            .background(if (on) palette.accent else palette.surfaceHigh, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            DayOfWeek.of(d).getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                            style = MaterialTheme.typography.labelLarge, color = if (on) palette.onAccent else palette.ink
                        )
                    }
                }
            }

            LatelyButton(
                "Save", onClick = {
                    onSave(initial.copy(label = label.trim().ifEmpty { "Reminder" }, time = time, until = until, everyHours = every, days = days, enabled = true, kind = kind, message = message.trim(), style = style))
                },
                enabled = days.isNotEmpty() && (every == 0 || !until.isBefore(time)),
                modifier = Modifier.fillMaxWidth()
            )
            if (!isNew) LatelyButton("Delete", onClick = onDelete, style = ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
            LatelyButton("Cancel", onClick = onDismiss, style = ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
        }
    }

    picking?.let { which ->
        TimeDialog(
            initial = if (which == "start") time else until,
            onDismiss = { picking = null },
            onConfirm = { t -> if (which == "start") time = t else until = t; picking = null }
        )
    }
}

private fun playSound(context: android.content.Context, sound: ReminderSound) {
    val id = sound.raw ?: return
    runCatching {
        MediaPlayer.create(context, id)?.apply { setOnCompletionListener { it.release() }; start() }
    }
}
