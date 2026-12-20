package com.lately.app.domain

import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CheckInQuestionsTest {
    private val day = LocalDate.of(2026, 5, 1)

    @Test fun alwaysReturnsAQuestion() {
        for (s in 0..20) assertTrue(CheckInQuestions.pick(null, day, null, s).text.isNotBlank())
    }

    @Test fun askingAgainGivesADifferentOne() {
        assertNotEquals(CheckInQuestions.pick(null, day, Mood.CALM, 0), CheckInQuestions.pick(null, day, Mood.CALM, 1))
    }
}