package com.lately.app.domain

import androidx.compose.runtime.Immutable

/**
 * How Blossom's face looks. All values are plain floats so two expressions can be blended
 * smoothly while the face morphs from one mood to another.
 */
@Immutable
data class FaceExpression(
    val open: Float,     // eye openness, 0 closed .. 1.1 wide
    val curve: Float,    // mouth: -1 down .. 1 up
    val grin: Float,     // 0 closed mouth .. 1 open smile
    val cheeks: Float,   // blush strength 0..1
    val brow: Float,     // -1 angry (inner ends down) .. 1 worried (inner ends up), 0 none
    val happyEyes: Float, // 0 normal eyes .. 1 upturned arcs
    val ears: Float = 0.3f, // -1 flat back .. 1 perked up
    val sparkle: Float = 0f // 0 normal eyes .. 1 star-glint eyes and a bouncy body (excited)
) {
    companion object {
        val Neutral = FaceExpression(0.8f, 0.45f, 0f, 0.35f, 0f, 0f)

        /** From an average score of 1..5. Never frowns: this is time given, not a judgment. */
        fun fromAverage(average: Float?): FaceExpression {
            if (average == null) return Neutral
            val m = ((average - 1f) / 4f).coerceIn(0f, 1f)
            return FaceExpression(
                open = 0.45f + 0.55f * m,
                curve = 0.3f + 0.6f * m,
                grin = ((m - 0.62f) / 0.38f).coerceIn(0f, 1f),
                cheeks = 0.3f + 0.35f * m,
                brow = 0f,
                happyEyes = 0f,
                ears = 0.2f + 0.5f * m
            )
        }
    }
}

/** The ten feelings from the product doc. */
enum class Mood(
    val key: String,
    val label: String,
    val hex: String,
    val expression: FaceExpression
) {
    HAPPY("happy", "Happy", "#FFD166", FaceExpression(0.95f, 0.85f, 0.7f, 0.65f, 0f, 0f, 0.6f)),
    CALM("calm", "Calm", "#8FDCBF", FaceExpression(0.5f, 0.45f, 0f, 0.35f, 0f, 0f, 0.25f)),
    EXCITED("excited", "Excited", "#FF8A4C", FaceExpression(1.05f, 1f, 1f, 0.8f, 0f, 0f, 1f, sparkle = 1f)),
    SAD("sad", "Sad", "#8EC5FF", FaceExpression(0.8f, -0.45f, 0f, 0f, 0.7f, 0f, -0.8f)),
    TIRED("tired", "Tired", "#8E86E8", FaceExpression(0.18f, 0.05f, 0f, 0.2f, 0f, 0f, -0.55f)),
    ANXIOUS("anxious", "Anxious", "#E08CF0", FaceExpression(1.1f, -0.1f, 0f, 0.1f, 0.85f, 0f, 0.9f)),
    FRUSTRATED("frustrated", "Frustrated", "#FF6B7A", FaceExpression(0.7f, -0.35f, 0f, 0.15f, -0.9f, 0f, -0.3f)),
    FOCUSED("focused", "Focused", "#3FC1C9", FaceExpression(0.78f, 0.1f, 0f, 0.1f, -0.25f, 0f, 0.8f)),
    GRATEFUL("grateful", "Grateful", "#F5A3C7", FaceExpression(0f, 0.75f, 0.2f, 0.85f, 0f, 1f, 0.4f)),
    NOT_SURE("not_sure", "Not sure", "#C9C5D6", FaceExpression(0.9f, 0f, 0f, 0.1f, 0.25f, 0f, 0.1f));

    companion object {
        fun fromKey(key: String?): Mood? = entries.firstOrNull { it.key == key }
    }
}

enum class Strength(val level: Int, val label: String) {
    GENTLE(1, "Gentle"),
    MEDIUM(2, "Medium"),
    STRONG(3, "Strong");

    companion object {
        fun fromLevel(level: Int): Strength = entries.firstOrNull { it.level == level } ?: MEDIUM
    }
}

enum class MoodContext(val key: String, val label: String) {
    STUDY("study", "Study"),
    FRIENDS("friends", "Friends"),
    REST("rest", "Rest"),
    WORK("work", "Work"),
    HEALTH("health", "Health"),
    OTHER("other", "Something else");

    companion object {
        fun parse(csv: String): Set<MoodContext> =
            csv.split(',').mapNotNull { k -> entries.firstOrNull { it.key == k.trim() } }.toSet()

        fun encode(items: Set<MoodContext>): String = items.joinToString(",") { it.key }
    }
}

/** Writing prompts for the journal. Gentle and open, never leading. */
val JournalPrompts: List<String> = listOf(
    "What gave me energy today?",
    "What took more of me than I expected?",
    "One small thing I'm glad happened",
    "What do I want more of this week?",
    "Something I'm carrying right now",
    "A moment I want to remember",
    "What would feel kind to do for myself?",
    "Who did I think about today?"
)

private val MoodPrompts: Map<Mood, List<String>> = mapOf(
    Mood.HAPPY to listOf("What made today feel good?", "Who would I love to tell about this?"),
    Mood.CALM to listOf("What helped me feel settled?", "Where in my day was there room to breathe?"),
    Mood.EXCITED to listOf("What am I looking forward to?", "What is this energy asking me to do?"),
    Mood.SAD to listOf("What does this feeling need from me?", "Who or what feels like a safe place right now?"),
    Mood.TIRED to listOf("What drained me, and what could refill me?", "What can I put down for tonight?"),
    Mood.ANXIOUS to listOf("What is the worry, in one sentence?", "What is one thing I can control today?"),
    Mood.FRUSTRATED to listOf("What got in the way today?", "What would I say if nobody could hear?"),
    Mood.FOCUSED to listOf("What am I working toward?", "What helped me stay in the zone?"),
    Mood.GRATEFUL to listOf("What am I thankful for right now?", "Who made a difference this week?"),
    Mood.NOT_SURE to listOf("What do I notice in my body right now?", "If this feeling had a color, what would it be?")
)

/** Prompts that fit [mood] first, then the general ones. */
fun promptsFor(mood: Mood?): List<String> = (MoodPrompts[mood].orEmpty() + JournalPrompts).distinct()