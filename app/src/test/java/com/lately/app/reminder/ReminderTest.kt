package com.lately.app.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime

class ReminderTest {
    // 2026-03-09 is a Monday.
    private val monday9am = LocalDateTime.of(2026, 3, 9, 9, 0)

    @Test fun dailyLaterToday() {
        val r = Reminder("a", "x", LocalTime.of(20, 30))
        assertEquals(LocalDateTime.of(2026, 3, 9, 20, 30), r.nextFire(monday9am))
    }

    @Test fun dailyAlreadyPassedGoesToTomorrow() {
        val r = Reminder("a", "x", LocalTime.of(8, 0))
        assertEquals(LocalDateTime.of(2026, 3, 10, 8, 0), r.nextFire(monday9am))
    }

    @Test fun weekendOnlySkipsToSaturday() {
        val r = Reminder("a", "x", LocalTime.of(10, 0), days = setOf(6, 7))
        assertEquals(LocalDateTime.of(2026, 3, 14, 10, 0), r.nextFire(monday9am))
    }

    @Test fun everyTwoHoursPicksTheNextSlot() {
        val r = Reminder("a", "x", LocalTime.of(8, 0), everyHours = 2, until = LocalTime.of(20, 0))
        assertEquals(LocalDateTime.of(2026, 3, 9, 10, 0), r.nextFire(monday9am))
    }

    @Test fun everyHoursRollsToNextDayAfterUntil() {
        val r = Reminder("a", "x", LocalTime.of(8, 0), everyHours = 3, until = LocalTime.of(14, 0))
        assertEquals(LocalDateTime.of(2026, 3, 10, 8, 0), r.nextFire(LocalDateTime.of(2026, 3, 9, 15, 0)))
    }

    @Test fun noDaysNeverFires() = assertNull(Reminder("a", "x", LocalTime.NOON, days = emptySet()).nextFire(monday9am))

    @Test fun encodeDecodeRoundTrip() {
        val r = Reminder("id1", "Morning hello", LocalTime.of(7, 45), setOf(1, 3, 5), 2, LocalTime.of(19, 0), false)
        assertEquals(r, Reminder.decode(r.encode()))
    }

    @Test fun wellbeingAlarmRoundTrip() {
        val r = Reminder("w1", "Close your eyes", LocalTime.of(15, 0), kind = ReminderKind.WELLBEING, message = "Rest, now.", style = ReminderStyle.ALARM)
        assertEquals(r, Reminder.decode(r.encode()))
    }

    @Test fun oldSavedRemindersStillLoad() {
        val old = "main|Daily check-in|20:30|1234567|0|21:00|true"
        val r = Reminder.decode(old)!!
        assertEquals(ReminderKind.CHECKIN, r.kind)
        assertEquals(ReminderStyle.NOTIFICATION, r.style)
    }
}