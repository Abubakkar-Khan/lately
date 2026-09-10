package com.lately.app.domain.usecase

import com.lately.app.data.model.AreaCheckInEntity
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.LifeAreaEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class GetWeeklyInsightsUseCaseTest {

    private lateinit var useCase: GetWeeklyInsightsUseCase

    private val relArea = LifeAreaEntity("relationships", "Relationships", "❤️", "#F6A6B8", true, 0)
    private val restArea = LifeAreaEntity("rest", "Rest", "😴", "#C7B9E5", true, 1)
    private val learnArea = LifeAreaEntity("learning", "Learning", "📚", "#B9A6DB", true, 2)

    @Before
    fun setUp() {
        useCase = GetWeeklyInsightsUseCase()
    }

    @Test
    fun `when data is present, identifies going well, could use love, and small win`() {
        val checkIns = listOf(
            DailyCheckInEntity(id = 1, dateString = "2026-09-01", overallMood = 4),
            DailyCheckInEntity(id = 2, dateString = "2026-09-02", overallMood = 3)
        )

        val areaCheckIns = listOf(
            AreaCheckInEntity(checkInId = 1, areaId = "relationships", feeling = 4),
            AreaCheckInEntity(checkInId = 2, areaId = "relationships", feeling = 4), // avg 4.0 -> Going well
            AreaCheckInEntity(checkInId = 1, areaId = "learning", feeling = 3),
            AreaCheckInEntity(checkInId = 2, areaId = "learning", feeling = 3),      // avg 3.0 -> Small win
            AreaCheckInEntity(checkInId = 1, areaId = "rest", feeling = 2),
            AreaCheckInEntity(checkInId = 2, areaId = "rest", feeling = 1)          // avg 1.5 -> Could use love
        )

        val insights = useCase.execute(
            areas = listOf(relArea, restArea, learnArea),
            checkIns = checkIns,
            areaCheckIns = areaCheckIns
        )

        assertNotNull(insights.goingWellArea)
        assertEquals("relationships", insights.goingWellArea?.id)

        assertNotNull(insights.couldUseLoveArea)
        assertEquals("rest", insights.couldUseLoveArea?.id)

        assertNotNull(insights.smallWinArea)
        assertEquals("learning", insights.smallWinArea?.id)
    }

    @Test
    fun `when no entries exist, returns empty insights`() {
        val insights = useCase.execute(
            areas = listOf(relArea),
            checkIns = emptyList(),
            areaCheckIns = emptyList()
        )

        assertNull(insights.goingWellArea)
        assertNull(insights.couldUseLoveArea)
        assertNull(insights.smallWinArea)
    }
}
