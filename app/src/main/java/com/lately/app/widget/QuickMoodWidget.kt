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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * A home-screen widget with all ten moods. Tapping one saves a mood-only check-in for today, unless
 * today already has a check-in, in which case it just opens the app so nothing is overwritten.
 */
class QuickMoodWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { manager.updateAppWidget(it, build(context, null)) }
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
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(ComponentName(context, QuickMoodWidget::class.java))
                ids.forEach { manager.updateAppWidget(it, build(context, message)) }
            } finally {
                pending.finish()
            }
        }
    }

    private fun build(context: Context, message: String?): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_quick)
        if (message != null) views.setTextViewText(R.id.widget_title, message)
        mapOf(
            R.id.mood_happy to "happy", R.id.mood_calm to "calm", R.id.mood_excited to "excited",
            R.id.mood_sad to "sad", R.id.mood_tired to "tired", R.id.mood_anxious to "anxious",
            R.id.mood_frustrated to "frustrated", R.id.mood_focused to "focused", R.id.mood_grateful to "grateful",
            R.id.mood_not_sure to "not_sure"
        ).forEach { (id, key) ->
            val intent = Intent(context, QuickMoodWidget::class.java)
                .setAction(ACTION_MOOD).putExtra(EXTRA_MOOD, key).setData(Uri.parse("lately://widget/$key"))
            views.setOnClickPendingIntent(
                id, PendingIntent.getBroadcast(context, key.hashCode(), intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            )
        }
        views.setOnClickPendingIntent(
            R.id.widget_title,
            PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        )
        return views
    }

    companion object {
        const val ACTION_MOOD = "com.lately.app.WIDGET_MOOD"
        const val EXTRA_MOOD = "mood"
    }
}
