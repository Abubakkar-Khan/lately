package com.lately.app.domain

import com.lately.app.data.local.DaySummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class GameTest {
    private val today = LocalDate.of(2026, 3, 10)
    private fun days(vararg back: Long) = back.map { today.minusDays(it) }.toSet()

    @Test fun xpForADay() {
        assertEquals(20, Game.xpForDay(DaySummary("2026-03-10", false, false, 0)))
        assertEquals(20 + 5 + 5 + 3 * 4, Game.xpForDay(DaySummary("2026-03-10", true, true, 4)))
    }

    @Test fun levelsGrowAndTitlesExist() {
        assertEquals(1, Game.levelFor(0))
        assertEquals(1, Game.levelFor(59))
        assertEquals(2, Game.levelFor(60))
        assertEquals(3, Game.levelFor(240))
        for (level in 1..20) {
            assertEquals(level, Game.levelFor(Game.xpAtLevel(level)))
            assertTrue(Game.titleFor(level).isNotBlank())
        }
    }

    @Test fun streakCountsDaysInARow() {
        assertEquals(3, Game.currentStreak(days(0, 1, 2), today))
        assertEquals(0, Game.currentStreak(emptySet(), today))
    }

    @Test fun streakStillAliveBeforeTodaysCheckIn() {
        assertEquals(2, Game.currentStreak(days(1, 2), today))
    }

    @Test fun oneMissedDayAWeekIsForgiven() {
        // Missed day 2 only: forgiven, the four check-ins all count.
        assertEquals(4, Game.currentStreak(days(0, 1, 3, 4), today))
    }

    @Test fun twoMissesCloseTogetherBreakTheStreak() {
        // Day 2 is forgiven, day 4 is a second miss within a week: the streak is days 0, 1 and 3.
        assertEquals(3, Game.currentStreak(days(0, 1, 3, 5, 6), today))
    }

    @Test fun bestStreakFindsTheLongestRun() {
        assertEquals(3, Game.bestStreak(days(0, 10, 11, 12)))
    }

    @Test fun threeDistinctQuestsEveryDay() {
        for (d in 0L..30L) {
            val quests = Game.questsFor(today.plusDays(d), null, 0, 3)
            assertEquals(3, quests.size)
            assertEquals(3, quests.map { it.id }.toSet().size)
            assertEquals("hello", quests.first().id)
        }
    }

    @Test fun questsCompleteFromTheDay() {
        val done = DaySummary(today.toString(), true, true, 3)
        Game.questsFor(today, done, 1, 3).forEach { assertTrue(it.id, it.done) }
    }
}