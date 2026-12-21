package com.lately.app.reminder

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lately.app.LatelyApplication
import com.lately.app.R
import com.lately.app.data.LocalAppPrefs
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.FaceExpression
import com.lately.app.domain.Mood
import com.lately.app.domain.model.PetalData
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.LatelyTheme
import com.lately.app.ui.theme.rememberFlowClock
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.sin

/**
 * The full-screen reminder: Blossom in the middle of the whole screen, the words you wrote, and two
 * buttons, Snooze and Done. It opens over the lock screen and turns the screen on. A loud alarm also
 * plays a repeating sound on the alarm volume at full level and vibrates until you press a button
 * (it stops itself after five minutes).
 */
class AlarmActivity : ComponentActivity() {
    private var player: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private val handler = Handler(Looper.getMainLooper())
    private var reminderId = ""
    private var loud = false
    private var savedAlarmVolume = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Show over the lock screen and wake the phone.
        window.addFlags(
            WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
        )
        enableEdgeToEdge()
        handle(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handle(intent)
    }

    private fun handle(intent: Intent) {
        if (intent.getBooleanExtra(EXTRA_STOP, false)) { finishReminder(snooze = false); return }
        reminderId = intent.getStringExtra(ReminderAlarms.EXTRA_ID) ?: ""
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val body = intent.getStringExtra(EXTRA_BODY).orEmpty()
        val eyesClosed = intent.getBooleanExtra(EXTRA_EYES_CLOSED, false)
        loud = intent.getBooleanExtra(EXTRA_LOUD, false)
        if (loud) startAlarm()
        val store = ReminderStore((application as LatelyApplication).prefs)
        val cachedTheme = getSharedPreferences("lately", MODE_PRIVATE).getString("theme", "DARK") ?: "DARK"
        setContent {
            LatelyTheme(themeMode = cachedTheme) {
                CompositionLocalProvider(LocalAppPrefs provides (application as LatelyApplication).prefs) {
                    AlarmScreen(
                        title = title, body = body, eyesClosed = eyesClosed, loud = loud,
                        snoozeMinutes = store.snoozeMinutes,
                        onSnooze = { finishReminder(snooze = true) },
                        onDone = { finishReminder(snooze = false) }
                    )
                }
            }
        }
    }

    private fun startAlarm() {
        stopAlarm()
        val audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        savedAlarmVolume = audio.getStreamVolume(AudioManager.STREAM_ALARM)
        audio.setStreamVolume(AudioManager.STREAM_ALARM, audio.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)
        runCatching {
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
                )
                resources.openRawResourceFd(R.raw.alarm_loud).use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
                isLooping = true
                setVolume(1f, 1f)
                prepare()
                start()
            }
        }
        @Suppress("DEPRECATION")
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 700, 350), 0))
        // A safety stop, so a forgotten alarm never rings all day.
        handler.postDelayed({ stopAlarm() }, 5 * 60 * 1000L)
    }

    private fun stopAlarm() {
        handler.removeCallbacksAndMessages(null)
        runCatching { player?.stop() }
        player?.release()
        player = null
        vibrator?.cancel()
        if (savedAlarmVolume >= 0) {
            (getSystemService(Context.AUDIO_SERVICE) as AudioManager).setStreamVolume(AudioManager.STREAM_ALARM, savedAlarmVolume, 0)
            savedAlarmVolume = -1
        }
    }

    private fun finishReminder(snooze: Boolean) {
        stopAlarm()
        if (reminderId.isNotEmpty()) {
            (getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).cancel(reminderId.hashCode())
            if (snooze) {
                val store = ReminderStore((application as LatelyApplication).prefs)
                ReminderAlarms.snooze(applicationContext, reminderId, store.snoozeMinutes)
            }
        }
        finish()
    }

    override fun onDestroy() {
        stopAlarm()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_TITLE = "title"
        const val EXTRA_BODY = "body"
        const val EXTRA_LOUD = "loud"
        const val EXTRA_EYES_CLOSED = "eyesClosed"
        const val EXTRA_STOP = "stop"

        fun intent(context: Context, id: String, title: String, body: String, loud: Boolean, eyesClosed: Boolean): Intent =
            Intent(context, AlarmActivity::class.java)
                .putExtra(ReminderAlarms.EXTRA_ID, id).putExtra(EXTRA_TITLE, title).putExtra(EXTRA_BODY, body)
                .putExtra(EXTRA_LOUD, loud).putExtra(EXTRA_EYES_CLOSED, eyesClosed)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
    }
}

@Composable
private fun AlarmScreen(
    title: String, body: String, eyesClosed: Boolean, loud: Boolean, snoozeMinutes: Int,
    onSnooze: () -> Unit, onDone: () -> Unit
) {
    val palette = Lately.palette
    val clock = rememberFlowClock(running = true)
    // A loud alarm cannot be swiped away by accident: you press Snooze or Done.
    BackHandler(enabled = loud) { }
    BackHandler(enabled = !loud) { onDone() }
    val demo = remember {
        listOf("#F28BA8" to 4, "#7DB4F5" to 5, "#FFD166" to 4, "#A8D672" to 5, "#B79CF2" to 4, "#6FD6C0" to 5).mapIndexed { i, (hex, score) ->
            PetalData(LifeAreaEntity("alarm$i", "", "leaf", hex, i), score)
        }
    }
    val face = remember(eyesClosed) {
        if (eyesClosed) FaceExpression(open = 0f, curve = 0.7f, grin = 0f, cheeks = 0.7f, brow = 0f, happyEyes = 0f, ears = 0.2f)
        else Mood.CALM.expression.copy(open = 0.9f)
    }
    val time = remember { LocalTime.now().format(DateTimeFormatter.ofPattern("h:mm a")) }
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(lerp(palette.bg, palette.accent, 0.16f), palette.bg)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 20.dp)
    ) {
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(time, style = MaterialTheme.typography.labelLarge, color = palette.inkSoft)
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(320.dp), contentAlignment = Alignment.Center) {
                if (loud) Canvas(Modifier.fillMaxSize()) {
                    // Rings pulse outward so a loud alarm is impossible to miss.
                    for (k in 0..2) {
                        val f = ((clock.value * 0.9f + k / 3f) % 1f)
                        drawCircle(palette.accent.copy(alpha = 0.35f * (1f - f)), size.minDimension * (0.35f + 0.15f * f * 2f), center, style = androidx.compose.ui.graphics.drawscope.Stroke(4.dp.toPx()))
                    }
                }
                // Blossom breathes slowly, which is calming.
                Box(Modifier.graphicsLayer { val s = 1f + 0.04f * sin(clock.value * 1.6f); scaleX = s; scaleY = s }) {
                    LatelyFlower(petals = demo, expression = face, modifier = Modifier.size(280.dp), ambient = false)
                }
            }
            Spacer(Modifier.height(18.dp))
            Text(title, style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
            if (body.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(body, style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center)
            }
            Spacer(Modifier.weight(1.2f))
            LatelyButton("I'm done", onDone, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            LatelyButton("Snooze $snoozeMinutes min", onSnooze, style = ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
        }
    }
}
