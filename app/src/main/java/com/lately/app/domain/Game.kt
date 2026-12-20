package com.lately.app.domain

import com.lately.app.data.local.DaySummary
import java.time.LocalDate
import kotlin.math.sqrt

/**
 * The game layer, kept gentle: XP is worked out from what you already did, streaks forgive one
 * missed day a week, and nothing is ever taken away. Pure Kotlin so it is easy to test.
 */
object Game {
    const val CHECK_IN_XP = 20
    const val MOOD_XP = 5
    const val NOTE_XP = 5
    const val AREA_XP = 3
    const val JOURNAL_XP = 15
    const val KEEPSAKE_XP = 30

    fun xpForDay(d: DaySummary): Int =
        CHECK_IN_XP + (if (d.hasMood) MOOD_XP else 0) + (if (d.hasNote) NOTE_XP else 0) + d.areas * AREA_XP

    /** XP from history alone. Quest rewards are added on top (see [GameState.totalXp]). */
    fun earnedXp(days: List<DaySummary>, journalEntries: Int, keepsakes: Int): Int =
        days.sumOf { xpForDay(it) } + journalEntries * JOURNAL_XP + keepsakes * KEEPSAKE_XP

    // ---- Levels --------------------------------------------------------------------------

    private val titles = listOf(
        "Seed", "Sprout", "Seedling", "Bud", "Little bloom", "Blossom", "Garden friend",
        "Petal keeper", "Sun chaser", "Evergreen", "Meadow", "Wildflower"
    )

    fun xpAtLevel(level: Int): Int = 60 * (level - 1) * (level - 1)

    fun levelFor(xp: Int): Int = 1 + sqrt(xp.coerceAtLeast(0) / 60.0).toInt()

    fun titleFor(level: Int): String = titles.getOrElse(level - 1) { "Wildflower ${level - titles.size + 1}" }

    // ---- Streaks -------------------------------------------------------------------------

    /**
     * Days in a row ending at [end], forgiving one missed day in any week. A forgiven day keeps the
     * streak alive but does not add to the count.
     */
    fun streakEndingAt(days: Set<LocalDate>, end: LocalDate): Int {
        if (days.isEmpty()) return 0
        val earliest = days.min()
        var d = end
        var count = 0
        var sinceMiss = 7
        while (!d.isBefore(earliest)) {
            if (d in days) {
                count++
                sinceMiss++
            } else {
                if (sinceMiss < 7) break
                sinceMiss = 0
            }
            d = d.minusDays(1)
        }
        return count
    }

    /** Today counts if checked in; otherwise the streak is still alive through yesterday. */
    fun currentStreak(days: Set<LocalDate>, today: LocalDate): Int =
        if (today in days) streakEndingAt(days, today) else streakEndingAt(days, today.minusDays(1))

    fun bestStreak(days: Set<LocalDate>): Int = days.maxOfOrNull { streakEndingAt(days, it) } ?: 0

    // ---- Quests --------------------------------------------------------------------------

    data class Quest(val id: String, val title: String, val hint: String, val reward: Int, val done: Boolean)

    private data class QuestDef(val id: String, val title: String, val hint: String, val reward: Int)

    private val pool = listOf(
        QuestDef("hello", "Say hello", "Do today's check-in", 10),
        QuestDef("feeling", "Name the feeling", "Pick a mood", 8),
        QuestDef("flower", "Full flower", "Score every area today", 12),
        QuestDef("words", "A few words", "Add a note or write in the journal", 10),
        QuestDef("page", "Fresh page", "Finish a journal entry", 12)
    )

    /** "Say hello" every day, plus two more picked by the date, so the set changes daily. */
    fun questsFor(date: LocalDate, today: DaySummary?, journalToday: Int, areaCount: Int): List<Quest> {
        val extras = pool.drop(1)
        val seed = date.toEpochDay().toInt()
        val first = extras[Math.floorMod(seed, extras.size)]
        val second = extras[Math.floorMod(seed / 3 + 1, extras.size)].let { if (it == first) extras[(extras.indexOf(it) + 1) % extras.size] else it }
        return listOf(pool[0], first, second).map { q ->
            val done = when (q.id) {
                "hello" -> today != null
                "feeling" -> today?.hasMood == true
                "flower" -> today != null && areaCount > 0 && today.areas >= areaCount
                "words" -> today?.hasNote == true || journalToday > 0
                "page" -> journalToday > 0
                else -> false
            }
            Quest(q.id, q.title, q.hint, q.reward, done)
        }
    }
}

/** What the screens show. */
data class GameState(
    val totalXp: Int,
    val dew: Int,
    val level: Int,
    val title: String,
    val xpIntoLevel: Int,
    val xpForNext: Int,
    val streak: Int,
    val bestStreak: Int,
    val quests: List<Game.Quest>
) {
    val progress: Float get() = if (xpForNext <= 0) 1f else (xpIntoLevel.toFloat() / xpForNext).coerceIn(0f, 1f)
}

/** Things Dew (earned XP) can be spent on. Ids look like "shape:SPOON". Anything not listed is free. */
object Shop {
    val prices: Map<String, Int> = buildMap {
        put("kind:MOCHI", 60)
        mapOf("BOW" to 40, "GLASSES" to 40, "SHADES" to 60, "SPARKLES" to 70, "PARTY" to 80, "HEADPHONES" to 90, "HALO" to 90, "WIZARD" to 100, "CROWN" to 120)
            .forEach { (k, v) -> put("accessory:$k", v) }
        mapOf("DAISY" to 40, "FLOWING" to 50, "SPOON" to 60, "BLADE" to 60, "CLOUD" to 80)
            .forEach { (k, v) -> put("shape:$k", v) }
        mapOf("GRADIENT" to 60, "STRIPES" to 60, "BUBBLES" to 90).forEach { (k, v) -> put("fill:$k", v) }
        mapOf("OCEAN" to 70, "CANDY" to 70, "COFFEE" to 80, "SUNSET" to 80, "NOIR" to 90, "NEON" to 100, "POP" to 100, "SPIDER" to 140)
            .forEach { (k, v) -> put("scheme:$k", v) }
        mapOf("PAPER" to 60, "PASTEL" to 60, "COFFEE" to 80, "SUNSET" to 80, "NOIR" to 90, "GLASS" to 90, "NEON" to 100, "POP" to 100, "SPIDER" to 140)
            .forEach { (k, v) -> put("theme:$k", v) }
        mapOf("CHUNKY" to 80, "OUTLINE" to 80, "SOFT" to 80, "GLASS" to 100).forEach { (k, v) -> put("style:$k", v) }
        mapOf("CLEAN" to 40, "SERIF" to 40, "TYPEWRITER" to 60, "HANDWRITTEN" to 60).forEach { (k, v) -> put("font:$k", v) }
    }

    fun price(id: String): Int = prices[id] ?: 0
}
