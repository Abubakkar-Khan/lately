package com.lately.app.domain

import java.time.LocalTime

/**
 * One warm line from Blossom for the Today page. It reads the mood, the time of day and the
 * week's balance. It is descriptive and kind, and never scolds or diagnoses.
 */
object BlossomSays {

    fun line(
        mood: Mood?,
        checkedIn: Boolean,
        hour: Int,
        quietArea: String?,   // an area that got little time this week, if any
        topArea: String?      // an area that got a lot of time this week, if any
    ): String {
        if (mood != null) {
            return when (mood) {
                Mood.HAPPY -> "Happy looks good on you. Hold onto this one."
                Mood.CALM -> "Nice and calm. Let the day stay this soft."
                Mood.EXCITED -> "All that sparkle! Where will you put it?"
                Mood.SAD -> "That sounds heavy. I'm right here, no need to fix it."
                Mood.TIRED -> "You sound tired. Rest counts as doing something."
                Mood.ANXIOUS -> "A lot is swirling. One slow breath, then one small step."
                Mood.FRUSTRATED -> "Ugh, that's a lot. It's okay to feel it."
                Mood.FOCUSED -> "In the zone. I'll be quiet and keep you company."
                Mood.GRATEFUL -> "A thankful heart is a lovely thing to carry around."
                Mood.NOT_SURE -> "Not sure is a real answer. We can just notice."
            }
        }
        if (checkedIn && quietArea != null) {
            return "$quietArea has been quiet this week. Only if you want to, a little time could help."
        }
        if (checkedIn && topArea != null) {
            return "$topArea has had a lot of you lately. Nice commitment."
        }
        if (checkedIn) return "That's today, done. Thanks for stopping by."
        return when (hour) {
            in 5..11 -> "Good morning. How are you arriving today?"
            in 12..16 -> "Hey you. Want to check in, even a little?"
            in 17..21 -> "Evening already. How did today treat you?"
            else -> "It's late. A tiny check-in, then sleep?"
        }
    }

    /** True when Blossom should look sleepy: late at night and no check-in yet. */
    fun isNight(now: LocalTime): Boolean = now.hour >= 23 || now.hour < 5

    /** A gentle nudge after the spinner lands on [area]. */
    fun spinNudge(area: String): String = "Your spin landed on $area. A little time for it today?"
}
