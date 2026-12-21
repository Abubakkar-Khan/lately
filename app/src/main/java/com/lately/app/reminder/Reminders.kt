package com.lately.app.reminder

import android.content.Context
import com.lately.app.LatelyApplication
import com.lately.app.data.AppPrefs
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

/** What a reminder is for. A check-in nudge uses Blossom's voice; a wellbeing break shows your own words. */
enum class ReminderKind { CHECKIN, WELLBEING }

/** How a reminder shows up. A loud alarm rings at full volume until you stop it, even in silent mode. */
enum class ReminderStyle(val label: String, val hint: String) {
    NOTIFICATION("Notification", "A normal notification"),
    FULLSCREEN("Full screen", "Takes over the screen with Blossom, even when locked"),
    ALARM("Loud alarm", "Full screen, very loud, vibrates until you stop it")
}

/** A ready-made wellbeing break: the name, the words shown, and the tone of Blossom's face. */
data class WellbeingTemplate(val label: String, val message: String, val eyesClosed: Boolean = false)

val WellbeingTemplates = listOf(
    WellbeingTemplate("Close your eyes", "Close your eyes for twenty seconds. Let your face soften.", eyesClosed = true),
    WellbeingTemplate("Breathe", "Breathe in for four, hold for four, out for six. Three times."),
    WellbeingTemplate("Drink water", "A glass of water, slowly. Your body will thank you."),
    WellbeingTemplate("Stretch", "Stand up, roll your shoulders, reach for the ceiling."),
    WellbeingTemplate("Look away", "Look at something far away for twenty seconds. Rest your eyes."),
    WellbeingTemplate("Posture check", "Drop your shoulders, unclench your jaw, sit tall."),
    WellbeingTemplate("Gratitude", "Name one thing that went okay today."),
    WellbeingTemplate("Short walk", "Walk for five minutes. No phone, just air.")
)

/**
 * One reminder. [everyHours] 0 means once a day at [time]; a number means "every N hours from
 * [time] until [until]". [days] are ISO day numbers, 1 Monday to 7 Sunday.
 */
data class Reminder(
    val id: String,
    val label: String,
    val time: LocalTime,
    val days: Set<Int> = setOf(1, 2, 3, 4, 5, 6, 7),
    val everyHours: Int = 0,
    val until: LocalTime = LocalTime.of(21, 0),
    val enabled: Boolean = true,
    val kind: ReminderKind = ReminderKind.CHECKIN,
    val message: String = "",
    val style: ReminderStyle = ReminderStyle.NOTIFICATION
) {
    /** Next moment this reminder should fire after [from], or null if it never will. */
    fun nextFire(from: LocalDateTime): LocalDateTime? {
        if (days.isEmpty()) return null
        for (offset in 0..7) {
            val date = from.toLocalDate().plusDays(offset.toLong())
            if (date.dayOfWeek.value !in days) continue
            val slots = if (everyHours <= 0) listOf(time) else {
                val list = mutableListOf<LocalTime>()
                var t = time
                while (!t.isAfter(until)) {
                    list += t
                    val next = t.plusHours(everyHours.toLong())
                    if (next.isBefore(t)) break // wrapped past midnight
                    t = next
                }
                list
            }
            slots.map { date.atTime(it) }.firstOrNull { it.isAfter(from) }?.let { return it }
        }
        return null
    }

    fun encode(): String = listOf(
        id, label.replace('|', ' ').replace('\n', ' '), time.toString(),
        days.sorted().joinToString(""), everyHours, until.toString(), enabled,
        kind.name, message.replace('|', ' ').replace('\n', ' '), style.name
    ).joinToString("|")

    companion object {
        fun decode(line: String): Reminder? = runCatching {
            val p = line.split('|')
            Reminder(
                id = p[0], label = p[1], time = LocalTime.parse(p[2]),
                days = p[3].mapNotNull { it.digitToIntOrNull() }.toSet(),
                everyHours = p[4].toInt(), until = LocalTime.parse(p[5]), enabled = p[6].toBoolean(),
                // Older saved reminders have no kind, message or style: they stay check-in notifications.
                kind = p.getOrNull(7)?.let { k -> ReminderKind.entries.firstOrNull { it.name == k } } ?: ReminderKind.CHECKIN,
                message = p.getOrNull(8).orEmpty(),
                style = p.getOrNull(9)?.let { s -> ReminderStyle.entries.firstOrNull { it.name == s } } ?: ReminderStyle.NOTIFICATION
            )
        }.getOrNull()
    }
}

/** The tone of the words in a notification. */
enum class ReminderVoice(val label: String, val lines: List<Pair<String, String>>) {
    CHEERFUL(
        "Cheerful", listOf(
            "Hey you!" to "Blossom is waving. Got a minute to check in?",
            "Little pop-in!" to "How's today treating you? Tell Blossom.",
            "Ta-da, it's check-in time" to "Two taps and you're done. Promise.",
            "Psst, sunshine" to "Your petals are waiting for their colors."
        )
    ),
    CALM(
        "Calm", listOf(
            "A quiet moment" to "Whenever you're ready, check in with yourself.",
            "Pause and breathe" to "How are you arriving right now?",
            "No rush" to "Blossom is here when you want to notice how you feel.",
            "A gentle nudge" to "A minute for you, if you have it."
        )
    ),
    SASSY(
        "Sassy", listOf(
            "Ahem." to "Blossom noticed you haven't checked in. Just saying.",
            "Plot twist" to "You have feelings. Come log them.",
            "Don't make Blossom sulk" to "One tiny check-in. You can do it.",
            "Ping!" to "Your flower is giving you the look."
        )
    ),
    POETIC(
        "Poetic", listOf(
            "The day is folding" to "What colour was it, really?",
            "Petals and passing hours" to "Where did your energy go today?",
            "A small lantern" to "Light it, and see how you feel.",
            "Between one hour and the next" to "Stop a moment. Listen in."
        )
    );

    companion object {
        fun from(key: String) = entries.firstOrNull { it.name == key } ?: CHEERFUL
    }
}

/**
 * Sounds a reminder can use. Files live in res/raw and are generated tones. They are referenced
 * by id (not by name) so release resource shrinking keeps them.
 */
enum class ReminderSound(val label: String, val raw: Int?) {
    POP("Pop", com.lately.app.R.raw.lately_pop),
    CHIME("Chime", com.lately.app.R.raw.lately_chime),
    BUBBLE("Bubble", com.lately.app.R.raw.lately_bubble),
    SPARKLE("Sparkle", com.lately.app.R.raw.lately_sparkle),
    SYSTEM("Phone default", null),
    SILENT("Silent", null);

    companion object {
        fun from(key: String) = entries.firstOrNull { it.name == key } ?: CHIME
    }
}

/** Reads and writes the list of reminders and the global reminder settings. */
class ReminderStore(private val prefs: AppPrefs) {
    fun all(): List<Reminder> = prefs.string(KEY, "").lines().mapNotNull { Reminder.decode(it) }

    fun save(list: List<Reminder>) = prefs.set(KEY, list.joinToString("\n") { it.encode() })

    fun upsert(r: Reminder) {
        val list = all()
        save(if (list.any { it.id == r.id }) list.map { if (it.id == r.id) r else it } else list + r)
    }

    fun remove(id: String) = save(all().filterNot { it.id == id })

    val voice: ReminderVoice get() = ReminderVoice.from(prefs.string(VOICE, "CHEERFUL"))
    val sound: ReminderSound get() = ReminderSound.from(prefs.string(SOUND, "CHIME"))
    val snoozeMinutes: Int get() = prefs.int(SNOOZE, 15)
    val skipWhenDone: Boolean get() = prefs.bool(SKIP_DONE, true)
    val quietOn: Boolean get() = prefs.bool(QUIET_ON, false)
    val quietStart: LocalTime get() = runCatching { LocalTime.parse(prefs.string(QUIET_START, "22:00")) }.getOrDefault(LocalTime.of(22, 0))
    val quietEnd: LocalTime get() = runCatching { LocalTime.parse(prefs.string(QUIET_END, "07:30")) }.getOrDefault(LocalTime.of(7, 30))
    val private: Boolean get() = prefs.bool(PRIVATE, false)

    fun isQuiet(at: LocalTime): Boolean {
        if (!quietOn) return false
        val s = quietStart
        val e = quietEnd
        return if (s <= e) at >= s && at < e else at >= s || at < e
    }

    companion object {
        const val KEY = "reminders"
        const val VOICE = "rem_voice"
        const val SOUND = "rem_sound"
        const val SNOOZE = "rem_snooze"
        const val SKIP_DONE = "rem_skip_done"
        const val QUIET_ON = "rem_quiet_on"
        const val QUIET_START = "rem_quiet_start"
        const val QUIET_END = "rem_quiet_end"
        const val PRIVATE = "rem_private"
    }
}

/**
 * The older "one daily reminder" API, kept so onboarding and the privacy toggle keep working.
 * It now maintains a single reminder named "main" inside the new list.
 */
object ReminderScheduler {
    /** The time of day a legacy period fires, or null when reminders are off. */
    fun timeFor(period: String, custom: String): LocalTime? = when (period) {
        "MORNING" -> LocalTime.of(8, 30)
        "AFTERNOON" -> LocalTime.of(13, 30)
        "EVENING" -> LocalTime.of(20, 30)
        "CUSTOM" -> runCatching { LocalTime.parse(custom) }.getOrDefault(LocalTime.of(20, 30))
        else -> null
    }

    fun schedule(context: Context, period: String, customTime: String, privateText: Boolean) {
        val app = context.applicationContext as LatelyApplication
        val store = ReminderStore(app.prefs)
        app.prefs.set(ReminderStore.PRIVATE, privateText)
        val time = timeFor(period, customTime)
        if (time == null) store.remove("main")
        else store.upsert(Reminder(id = "main", label = "Daily check-in", time = time))
        ReminderAlarms.rescheduleAll(app)
    }
}
