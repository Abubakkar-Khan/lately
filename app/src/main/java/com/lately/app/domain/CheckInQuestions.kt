package com.lately.app.domain

import com.lately.app.data.AppPrefs
import java.time.LocalDate

/** One question shown on the last step of a check-in, with a hint for the empty text box. */
data class CheckInQuestion(val text: String, val hint: String)

/**
 * The questions Blossom asks at the end of a check-in. A set of warm defaults (some for heavier
 * moods) plus any the person writes. Defaults can be switched off; custom ones can be deleted.
 */
object CheckInQuestions {
    val defaults: List<CheckInQuestion> = listOf(
        CheckInQuestion("What colored today, even a little?", "A moment, a person, a snack, a song..."),
        CheckInQuestion("What gave you energy today?", "Anything that made you feel more like you."),
        CheckInQuestion("What took more of you than you expected?", "No judgment. Just name it."),
        CheckInQuestion("What are you quietly proud of?", "Tiny things count double."),
        CheckInQuestion("What's on your mind right now?", "Say it messy. Nobody's grading."),
        CheckInQuestion("Who or what are you thankful for?", "Big or small, it all counts."),
        CheckInQuestion("What would make tomorrow a little kinder?", "One small thing is enough."),
        CheckInQuestion("What do you want to remember about today?", "A thought, a win, a rough patch...")
    )

    /** Offered first when the mood is heavy. */
    private val gentle = listOf(
        CheckInQuestion("What's the heaviest part right now?", "You can put it down here."),
        CheckInQuestion("What would help, even a tiny bit?", "A rest, a call, a walk, a snack...")
    )

    /** Offered first when the mood is bright. */
    private val bright = listOf(
        CheckInQuestion("What made today pop?", "Bottle it so you can open it later."),
        CheckInQuestion("What do you want more of?", "Save the recipe for a good day.")
    )

    const val CUSTOM_KEY = "customQuestions"
    const val OFF_KEY = "questionsOff"
    const val ENABLED_KEY = "questionsOn"

    fun custom(prefs: AppPrefs): List<String> =
        prefs.string(CUSTOM_KEY, "").lines().map { it.trim() }.filter { it.isNotEmpty() }

    fun addCustom(prefs: AppPrefs, text: String) {
        val clean = text.trim().replace('\n', ' ').take(90)
        if (clean.isEmpty() || clean in custom(prefs)) return
        prefs.set(CUSTOM_KEY, (custom(prefs) + clean).joinToString("\n"))
    }

    fun removeCustom(prefs: AppPrefs, text: String) =
        prefs.set(CUSTOM_KEY, custom(prefs).filterNot { it == text }.joinToString("\n"))

    fun offDefaults(prefs: AppPrefs): Set<Int> =
        prefs.string(OFF_KEY, "").split(',').mapNotNull { it.toIntOrNull() }.toSet()

    fun setDefaultOn(prefs: AppPrefs, index: Int, on: Boolean) {
        val off = offDefaults(prefs)
        prefs.set(OFF_KEY, (if (on) off - index else off + index).joinToString(","))
    }

    /** Every question that may be asked now. Never empty: falls back to the first default. */
    fun available(prefs: AppPrefs?): List<CheckInQuestion> {
        if (prefs == null) return defaults
        val off = offDefaults(prefs)
        val list = defaults.filterIndexed { i, _ -> i !in off } + custom(prefs).map { CheckInQuestion(it, "Write as much or as little as you like.") }
        return list.ifEmpty { listOf(defaults.first()) }
    }

    /** The question for [date] and [mood]; [shuffle] steps to the next one when the person asks for another. */
    fun pick(prefs: AppPrefs?, date: LocalDate, mood: Mood?, shuffle: Int): CheckInQuestion {
        val pool = available(prefs)
        val lead = when (mood) {
            Mood.SAD, Mood.ANXIOUS, Mood.FRUSTRATED, Mood.TIRED -> gentle
            Mood.HAPPY, Mood.EXCITED, Mood.GRATEFUL -> bright
            else -> emptyList()
        }
        // Heavy and bright moods get a fitting question first, then the rest rotate through.
        val ordered = lead + pool
        return ordered[Math.floorMod(date.toEpochDay().toInt() + shuffle, ordered.size)]
    }
}
