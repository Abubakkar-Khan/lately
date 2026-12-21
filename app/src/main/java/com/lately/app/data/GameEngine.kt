package com.lately.app.data

import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import com.lately.app.data.repository.LatelyRepository
import com.lately.app.domain.Counts
import com.lately.app.domain.Game
import com.lately.app.domain.GameState
import com.lately.app.domain.Milestones
import com.lately.app.domain.Shop
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

/**
 * Ties the pure rules in [Game] to the database and the small settings store.
 * Earned XP comes from history. Quest bonuses, spending and unlocks are kept in [AppPrefs].
 */
class GameEngine(
    private val repository: LatelyRepository,
    private val prefs: AppPrefs,
    scope: kotlinx.coroutines.CoroutineScope
) {

    /** Turn the whole game layer off from the shop screen; screens then hide the XP card. */
    val enabled: Boolean get() = prefs.bool(ENABLED, true)
    private val unlockAll: Boolean get() = prefs.bool(UNLOCK_ALL, false)

    private val unlocked: Set<String>
        get() = prefs.string(UNLOCKED, "").split(',').filter { it.isNotBlank() }.toSet()

    /** True when the item is free, bought, or everything is unlocked. Reads state, so UI updates. */
    fun isUnlocked(id: String): Boolean = Shop.price(id) == 0 || unlockAll || id in unlocked

    private fun claimedToday(): Set<String> {
        val today = LocalDate.now().toString()
        return prefs.string(CLAIMED, "").split(',').filter { it.startsWith("$today:") }.map { it.substringAfter(':') }.toSet()
    }

    fun isClaimed(questId: String): Boolean = questId in claimedToday()

    fun claim(quest: Game.Quest) {
        if (!quest.done || isClaimed(quest.id)) return
        val today = LocalDate.now().toString()
        val kept = prefs.string(CLAIMED, "").split(',').filter { it.startsWith("$today:") }
        prefs.set(CLAIMED, (kept + "$today:${quest.id}").joinToString(","))
        prefs.set(QUEST_XP, prefs.int(QUEST_XP, 0) + quest.reward)
    }

    // ---- Little things: tiny daily activities that earn Dew ----------------------------

    /** True when [id] was already done today. Reads state, so the UI updates. */
    fun activityDone(id: String): Boolean = prefs.string("act:$id", "") == LocalDate.now().toString()

    /** Marks [id] done for today and adds [reward] Dew (and XP). Returns false if it was already done. */
    fun completeActivity(id: String, reward: Int): Boolean {
        if (activityDone(id)) return false
        prefs.set("act:$id", LocalDate.now().toString())
        prefs.set(QUEST_XP, prefs.int(QUEST_XP, 0) + reward)
        return true
    }

    /** Today's gift: the same amount all day, between 5 and 15. */
    fun giftAmount(): Int = 5 + Math.floorMod(LocalDate.now().toEpochDay().toInt() * 7, 11)

    /** Saves "one good thing" as a short journal entry, so it is kept with your other writing. */
    suspend fun saveGoodThing(text: String) {
        val now = System.currentTimeMillis()
        repository.saveJournalEntry(
            com.lately.app.data.model.JournalEntryEntity(
                dateString = LocalDate.now().toString(), createdAt = now, updatedAt = now,
                body = text.trim(), prompt = "One good thing"
            )
        )
    }

    /** Spends Dew on [id]. Returns false when there is not enough. */
    fun buy(id: String, dew: Int): Boolean {
        val price = Shop.price(id)
        if (price == 0 || isUnlocked(id)) return true
        if (dew < price) return false
        prefs.set(SPENT, prefs.int(SPENT, 0) + price)
        prefs.set(UNLOCKED, (unlocked + id).joinToString(","))
        return true
    }

    /**
     * One shared stream for every screen that shows level, Dew or quests. Without sharing, each
     * screen would run its own set of database queries.
     */
    val state: kotlinx.coroutines.flow.StateFlow<GameState?> = combine(
        repository.daySummaries(),
        repository.journalDates(),
        repository.areasFlow(),
        repository.countsFlow(),
        snapshotFlow { prefs.snapshot() }
    ) { days, journal, areas, counts, saved ->
        val dates = days.map { LocalDate.parse(it.dateString) }.toSet()
        val keepsakes = Milestones.earned(Counts(counts.checkIns, counts.journal, counts.moodsTried)).size
        val questXp = saved[QUEST_XP]?.toIntOrNull() ?: 0
        val spent = saved[SPENT]?.toIntOrNull() ?: 0
        val xp = Game.earnedXp(days, journal.size, keepsakes) + questXp
        val level = Game.levelFor(xp)
        val today = LocalDate.now()
        val todayRow = days.firstOrNull { it.dateString == today.toString() }
        GameState(
            totalXp = xp,
            dew = (xp - spent).coerceAtLeast(0),
            level = level,
            title = Game.titleFor(level),
            xpIntoLevel = xp - Game.xpAtLevel(level),
            xpForNext = Game.xpAtLevel(level + 1) - Game.xpAtLevel(level),
            streak = Game.currentStreak(dates, today),
            bestStreak = Game.bestStreak(dates),
            quests = Game.questsFor(today, todayRow, journal.count { it == today.toString() }, areas.size)
        )
    }.distinctUntilChanged().stateIn(scope, kotlinx.coroutines.flow.SharingStarted.WhileSubscribed(5_000), null)

    /** The last level the person was congratulated for, so the pop-up shows once. */
    var lastLevelSeen: Int
        get() = prefs.int(LEVEL_SEEN, 0)
        set(v) = prefs.set(LEVEL_SEEN, v)

    companion object {
        const val ENABLED = "gameOn"
        const val UNLOCK_ALL = "unlockAll"
        const val UNLOCKED = "unlocked"
        const val CLAIMED = "claimed"
        const val QUEST_XP = "questXp"
        const val SPENT = "dewSpent"
        const val LEVEL_SEEN = "levelSeen"
    }
}

val LocalGame = staticCompositionLocalOf<GameEngine?> { null }
