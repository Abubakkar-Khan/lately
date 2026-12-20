package com.lately.app.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorRulesTest {
    @Test fun sameColorIsTooClose() = assertTrue(ColorRules.tooClose("#7DB4F5", "#7DB4F5"))

    @Test fun nearlySameIsTooClose() = assertTrue(ColorRules.tooClose("#7DB4F5", "#80B6F2"))

    @Test fun differentColorsAreFine() = assertFalse(ColorRules.tooClose("#7DB4F5", "#FFD166"))

    @Test fun badHexNeverConflicts() = assertFalse(ColorRules.tooClose("nope", "#FFFFFF"))

    @Test fun pickFreeAvoidsTakenColors() {
        val taken = mutableListOf<String>()
        repeat(12) { taken += ColorRules.pickFree(taken, listOf("#7DB4F5", "#A8D672")) }
        for (i in taken.indices) for (j in i + 1 until taken.size) {
            assertFalse("${taken[i]} vs ${taken[j]}", ColorRules.tooClose(taken[i], taken[j]))
        }
    }

    @Test fun hsvRoundTrip() {
        assertEquals("#FF0000", ColorRules.hsvToHex(0f, 1f, 1f))
        assertEquals("#00FF00", ColorRules.hsvToHex(120f, 1f, 1f))
        assertEquals("#FFFFFF", ColorRules.hsvToHex(0f, 0f, 1f))
    }

    @Test fun allMoodColorsAreDistinct() {
        val hexes = Mood.entries.map { it.hex }
        for (i in hexes.indices) for (j in i + 1 until hexes.size) {
            assertNull("${Mood.entries[i]} vs ${Mood.entries[j]}", ColorRules.conflict(hexes[i], listOf(hexes[j])))
        }
    }
}