package com.lately.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MilestonesTest {

    @Test
    fun nothingEarnedBeforeTheFirstCheckIn() {
        assertTrue(Milestones.earned(Counts()).isEmpty())
    }

    @Test
    fun keepsakesAppearAtTheirThresholdsAndStay() {
        val ids = { c: Counts -> Milestones.earned(c).map { it.id } }
        assertEquals(listOf("first"), ids(Counts(checkIns = 1)))
        assertTrue("week" in ids(Counts(checkIns = 7)))
        assertTrue("week" !in ids(Counts(checkIns = 6)))
        assertTrue("hundred" in ids(Counts(checkIns = 100)) && "first" in ids(Counts(checkIns = 100)))
        assertTrue("words" in ids(Counts(journal = 1)))
        assertTrue("allmoods" in ids(Counts(moodsTried = 10)) && "allmoods" !in ids(Counts(moodsTried = 9)))
    }

    @Test
    fun milestoneLinesOnlyOnTheExactCount() {
        assertNull(Milestones.justReached(6))
        assertNull(Milestones.justReached(8))
        assertTrue(Milestones.justReached(7)!!.contains("seven"))
        assertEquals(100, Milestones.CROWN_AT)
        assertTrue(Milestones.justReached(100)!!.contains("crown"))
    }
}
