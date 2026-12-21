package com.lately.app.ui.profile

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import com.lately.app.reminder.ReminderAlarms
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.OnResume
import com.lately.app.ui.components.SettingRow
import com.lately.app.ui.theme.Lately

private class Fix(val title: String, val why: String, val glyph: String, val open: () -> Unit)

private fun Context.go(intent: Intent) {
    runCatching { startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }.onFailure {
        // If a phone has no such page, the app's own settings page is the closest place.
        runCatching {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }
}

/** The extra "autostart" page some phone makers hide, if this phone is one of them. */
private fun makerAutostart(context: Context): Pair<String, Intent>? {
    val m = Build.MANUFACTURER.lowercase()
    return when {
        "xiaomi" in m || "redmi" in m || "poco" in m ->
            "Xiaomi" to Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"))
        "oppo" in m || "realme" in m || "oneplus" in m ->
            "Oppo" to Intent().setComponent(ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"))
        "vivo" in m || "iqoo" in m ->
            "Vivo" to Intent().setComponent(ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"))
        "huawei" in m || "honor" in m ->
            "Huawei" to Intent().setComponent(ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"))
        else -> null
    }
}

/**
 * Looks at every phone setting that can stop a reminder from arriving, and shows only the ones that
 * are a problem, each with a button that opens the right page. Rechecks when you come back from Settings.
 */
@Composable
fun ReminderHealthCard() {
    val palette = Lately.palette
    val context = LocalContext.current
    var check by remember { mutableIntStateOf(0) }
    OnResume { check++ }

    val fixes = remember(check) {
        buildList {
            if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) add(
                Fix("Turn on notifications", "Nothing can show without them.", "bell") {
                    context.go(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName))
                }
            )
            if (!ReminderAlarms.canScheduleExact(context)) add(
                Fix("Allow exact times", "Without this, some reminders can arrive minutes late.", "bell") {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        context.go(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
                    }
                }
            )
            if (Build.VERSION.SDK_INT >= 34 &&
                !(context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).canUseFullScreenIntent()
            ) add(
                Fix("Allow full-screen reminders", "Needed to take over a locked screen.", "bell") {
                    context.go(Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:${context.packageName}")))
                }
            )
            if (!Settings.canDrawOverlays(context)) add(
                Fix("Display over other apps", "Lets full-screen reminders open on top of what you are doing.", "eye") {
                    context.go(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
                }
            )
            if (!(context.getSystemService(Context.POWER_SERVICE) as PowerManager).isIgnoringBatteryOptimizations(context.packageName)) add(
                Fix("Don't restrict battery", "Stops the phone from silencing Lately when the app is closed.", "pulse") {
                    context.go(Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${context.packageName}")))
                }
            )
            makerAutostart(context)?.let { (maker, intent) ->
                add(
                    Fix("Allow autostart ($maker)", "$maker phones can stop closed apps. Open it and switch Lately on. This cannot be checked from here.", "shield") {
                        context.go(intent)
                    }
                )
            }
        }
    }

    if (fixes.isEmpty()) {
        LatelyCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GlyphIcon("check", palette.accent, size = 22.dp, strokeWidth = 2.6f)
                Text("Your phone is set up so reminders can arrive, even when the app is closed.", style = MaterialTheme.typography.bodyMedium)
            }
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                "${fixes.size} ${if (fixes.size == 1) "thing" else "things"} can stop reminders",
                style = MaterialTheme.typography.titleMedium
            )
            fixes.forEach { f -> SettingRow(f.title, subtitle = f.why, glyph = f.glyph, onClick = f.open) }
        }
    }
}