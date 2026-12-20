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
            val options = when (mood) {
                Mood.HAPPY -> listOf("Happy looks good on you. Hold onto this one.", "Look at you, glowing. Soak it in.", "A good day deserves a little dance. Wiggle, go on.")
                Mood.CALM -> listOf("Nice and calm. Let the day stay this soft.", "Slow and steady. This is a good place to be.", "Everything feels a bit quieter. Enjoy the hush.")
                Mood.EXCITED -> listOf("All that sparkle! Where will you put it?", "Ooh, you are buzzing! Ride that wave.", "Big energy today. Blossom can barely stay still.")
                Mood.SAD -> listOf("That sounds heavy. I'm right here, no need to fix it.", "Sad is allowed. I'll sit with you.", "Soft day, soft heart. Be kind to yourself.")
                Mood.TIRED -> listOf("You sound tired. Rest counts as doing something.", "Running low? A small pause is a good plan.", "Sleepy petals today. Take it easy.")
                Mood.ANXIOUS -> listOf("A lot is swirling. One slow breath, then one small step.", "That jittery feeling will pass. Breathe with me.", "Too many thoughts at once. Pick just one.")
                Mood.FRUSTRATED -> listOf("Ugh, that's a lot. It's okay to feel it.", "Grr. Fair enough. Let it out here.", "Something rubbed you the wrong way. Blossom gets it.")
                Mood.FOCUSED -> listOf("In the zone. I'll be quiet and keep you company.", "Locked in. Go get it.", "Deep focus mode. I won't say a word.")
                Mood.GRATEFUL -> listOf("A thankful heart is a lovely thing to carry around.", "Gratitude looks great on you.", "Warm and full. That's the good stuff.")
                Mood.NOT_SURE -> listOf("Not sure is a real answer. We can just notice.", "Foggy day? That's okay. We'll wander.", "No label needed. Just being here counts.")
            }
            return options[Math.floorMod(java.time.LocalDate.now().dayOfYear + hour / 6, options.size)]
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
