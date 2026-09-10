package com.lately.app.domain.usecase

import com.lately.app.data.model.AreaCheckInEntity
import com.lately.app.data.model.DailyCheckInEntity
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.model.LatelyInsights

class GetWeeklyInsightsUseCase {

    fun execute(
        areas: List<LifeAreaEntity>,
        checkIns: List<DailyCheckInEntity>,
        areaCheckIns: List<AreaCheckInEntity>
    ): LatelyInsights {
        if (areas.isEmpty() || checkIns.isEmpty() || areaCheckIns.isEmpty()) {
            return LatelyInsights()
        }

        // Calculate average feeling per area
        val areaAverages = areas.mapNotNull { area ->
            val scores = areaCheckIns.filter { it.areaId == area.id }.map { it.feeling }
            if (scores.isNotEmpty()) {
                Pair(area, scores.average())
            } else null
        }

        if (areaAverages.isEmpty()) return LatelyInsights()

        val sorted = areaAverages.sortedByDescending { it.second }
        val best = sorted.first()
        val lowest = sorted.last()

        val goingWell = best.first
        val couldUseLove = if (lowest.first.id != best.first.id && lowest.second < 2.5) lowest.first else null
        val smallWin = if (sorted.size > 1 && sorted[1].first.id != lowest.first.id) sorted[1].first else null

        return LatelyInsights(
            goingWellArea = goingWell,
            goingWellText = "You've felt good about this lately.",
            couldUseLoveArea = couldUseLove,
            couldUseLoveText = if (couldUseLove != null) "You've been feeling a little tired lately." else null,
            smallWinArea = smallWin,
            smallWinText = if (smallWin != null) "This has improved recently." else null
        )
    }
}
