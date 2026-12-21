package com.lately.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import com.lately.app.LatelyApplication
import com.lately.app.MainActivity
import com.lately.app.R
import com.lately.app.domain.FaceExpression
import com.lately.app.domain.Insights
import com.lately.app.domain.Mood
import com.lately.app.domain.model.Session
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.time.LocalDate
import java.time.LocalTime

/**
 * The home-screen widget: your Blossom as it is today (petals filled to today's levels, face for
 * today's mood), a greeting, your level and streak, and all ten moods as little faces. Tapping a face
 * saves a mood-only check-in for today. If today already has a check-in it just opens the app, so
 * nothing is overwritten.
 */
class QuickMoodWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val views = build(context, null)
                ids.forEach { manager.updateAppWidget(it, views) }
            } finally {
                pending.finish()
            }
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action != ACTION_MOOD) return
        val key = intent.getStringExtra(EXTRA_MOOD) ?: return
        val app = context.applicationContext as LatelyApplication
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val message = if (app.repository.getTodayCheckIn() == null) {
                    app.repository.saveCheckIn(emptyMap(), "", key, 2, emptySet())
                    "Saved. Nice one."
                } else {
                    context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    "Already checked in today."
                }
                update(context, message)
            } finally {
                pending.finish()
            }
        }
    }

    companion object {
        const val ACTION_MOOD = "com.lately.app.WIDGET_MOOD"
        const val EXTRA_MOOD = "mood"

        private val chips = mapOf(
            R.id.mood_happy to Mood.HAPPY, R.id.mood_calm to Mood.CALM, R.id.mood_excited to Mood.EXCITED,
            R.id.mood_sad to Mood.SAD, R.id.mood_tired to Mood.TIRED, R.id.mood_anxious to Mood.ANXIOUS,
            R.id.mood_frustrated to Mood.FRUSTRATED, R.id.mood_focused to Mood.FOCUSED,
            R.id.mood_grateful to Mood.GRATEFUL, R.id.mood_not_sure to Mood.NOT_SURE
        )

        /** Redraws every widget on the home screen. Safe to call from anywhere. */
        fun refreshAll(context: Context) {
            CoroutineScope(Dispatchers.IO).launch { runCatching { update(context, null) } }
        }

        private suspend fun update(context: Context, message: String?) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, QuickMoodWidget::class.java))
            if (ids.isEmpty()) return
            val views = build(context, message)
            ids.forEach { manager.updateAppWidget(it, views) }
        }

        private suspend fun build(context: Context, message: String?): RemoteViews {
            val app = context.applicationContext as LatelyApplication
            val repo = app.repository
            val user = (repo.sessionFlow().first() as? Session.Ready)?.user
            val areas = repo.getAreas()
            val scores = repo.getTodayScores()
            val mood = Mood.fromKey(repo.getTodayCheckIn()?.mood)
            val game = withTimeoutOrNull(1500) { app.game.state.filterNotNull().first() }
            val expression = mood?.expression ?: FaceExpression.fromAverage(Insights.overall(scores.values))
            val density = context.resources.displayMetrics.density

            val views = RemoteViews(context.packageName, R.layout.widget_quick)
            views.setImageViewBitmap(R.id.widget_flower, WidgetArt.flower(context, user, areas, scores, expression, app.prefs.string("faceCustom", "#FFD166"), (96 * density).toInt()))
            chips.forEach { (id, m) ->
                views.setImageViewBitmap(id, WidgetArt.moodBadge(context, user, m, (46 * density).toInt(), mood == m))
                val tap = Intent(context, QuickMoodWidget::class.java).setAction(ACTION_MOOD).putExtra(EXTRA_MOOD, m.key)
                    .setData(Uri.parse("lately://widget/${m.key}"))
                views.setOnClickPendingIntent(
                    id, PendingIntent.getBroadcast(context, m.key.hashCode(), tap, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                )
            }
            val hour = LocalTime.now().hour
            val greeting = when (hour) { in 5..11 -> "Morning"; in 12..16 -> "Hey"; in 17..21 -> "Evening"; else -> "Still up" }
            views.setTextViewText(R.id.widget_title, if (user != null) "$greeting, ${user.name}" else "Lately")
            views.setTextViewText(
                R.id.widget_sub,
                message ?: when {
                    user == null -> "Open Lately to get started"
                    mood != null -> "Feeling ${mood.label.lowercase()} today"
                    else -> "How are you feeling?"
                }
            )
            views.setTextViewText(
                R.id.widget_stats,
                if (game != null) "Level ${game.level}  ·  ${game.streak}-day streak" else LocalDate.now().dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() }
            )
            val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            views.setOnClickPendingIntent(R.id.widget_flower, open)
            views.setOnClickPendingIntent(R.id.widget_header, open)
            return views
        }
    }
}