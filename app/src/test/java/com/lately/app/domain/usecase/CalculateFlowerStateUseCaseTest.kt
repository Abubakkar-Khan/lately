package com.lately.app.domain.usecase

import com.lately.app.data.model.LifeAreaEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class CalculateFlowerStateUseCaseTest {

    private lateinit var useCase: CalculateFlowerStateUseCase

    private val testAreas = listOf(
        LifeAreaEntity("relationships", "Relationships", "❤️", "#F6A6B8", isSelected = true, displayOrder = 0),
        LifeAreaEntity("health", "Health", "💪", "#9FBE78", isSelected = true, displayOrder = 1),
        LifeAreaEntity("learning", "Learning", "📚", "#B9A6DB", isSelected = true, displayOrder = 2),
        LifeAreaEntity("work", "Work", "💼", "#91A9D6", isSelected = true, displayOrder = 3),
        LifeAreaEntity("rest", "Rest", "😴", "#C7B9E5", isSelected = true, displayOrder = 4)
    )

    @Before
    fun setUp() {
        useCase = CalculateFlowerStateUseCase()
    }

    @Test
    fun `when not checked in, returns neutral balanced bloom with inviting prompt`() {
        val state = useCase.execute(
            areas = testAreas,
            areaFeelings = null,
            overallMood = null
        )

        assertFalse(state.isCheckedInToday)
        assertEquals(5, state.petals.size)
        assertEquals("🌤️", state.centerMoodEmoji)
        assertEquals("How are things lately?", state.humanHeadline)
        assertEquals("Pause and check in.", state.humanSubtext)
        state.petals.forEach { petal ->
            assertEquals(0.65f, petal.level, 0.01f)
        }
    }

    @Test
    fun `when checked in with great feelings, scales petals accordingly`() {
        val feelings = mapOf(
            "relationships" to 4, // Great -> 1.0f
            "health" to 3,        // Good -> 0.80f
            "rest" to 1           // Needs love -> 0.35f
        )
        val state = useCase.execute(
            areas = testAreas,
            areaFeelings = feelings,
            overallMood = 4
        )

        assertTrue(state.isCheckedInToday)
        assertEquals("😊", state.centerMoodEmoji)
        assertEquals("Things are looking good.", state.humanHeadline)

        val relPetal = state.petals.first { it.areaId == "relationships" }
        assertEquals(1.0f, relPetal.level, 0.01f)
        assertEquals("Great", relPetal.scoreLabel)

        val healthPetal = state.petals.first { it.areaId == "health" }
        assertEquals(0.80f, healthPetal.level, 0.01f)
        assertEquals("Good", healthPetal.scoreLabel)

        val restPetal = state.petals.first { it.areaId == "rest" }
        assertEquals(0.35f, restPetal.level, 0.01f)
        assertEquals("Needs love", restPetal.scoreLabel)
    }

    @Test
    fun `when mood is low, provides gentle empathetic message`() {
        val state = useCase.execute(
            areas = testAreas,
            areaFeelings = mapOf("rest" to 1),
            overallMood = 1
        )

        assertTrue(state.isCheckedInToday)
        assertEquals("🌱", state.centerMoodEmoji)
        assertEquals("Be gentle with yourself.", state.humanHeadline)
    }
}
