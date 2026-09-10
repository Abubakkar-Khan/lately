package com.lately.app.domain.model

import androidx.compose.ui.graphics.Color
import com.lately.app.data.model.GoalEntity
import com.lately.app.data.model.LifeAreaEntity

data class PetalData(
    val areaId: String,
    val name: String,
    val iconEmoji: String,
    val color: Color,
    val level: Float, // 0.25f (Not great) to 1.0f (Great). 0.5f if neutral/unrated.
    val scoreLabel: String = ""
)

data class FlowerState(
    val petals: List<PetalData>,
    val centerMoodEmoji: String = "😊",
    val humanHeadline: String = "How are things lately?",
    val humanSubtext: String = "Pause and check in.",
    val isCheckedInToday: Boolean = false
)

data class DayScore(
    val dateString: String,
    val dayAbbreviation: String, // Mon, Tue, etc.
    val score: Int?, // 1..4 (or 1..5 for overall mood), null if no check-in
    val isToday: Boolean = false
)

data class CategoryWeeklyData(
    val area: LifeAreaEntity,
    val weeklyDays: List<DayScore>, // 7 days Mon-Sun
    val summaryText: String, // e.g. "Mostly good this week."
    val peakDayText: String, // e.g. "You felt best on Friday."
    val activeGoal: GoalEntity? = null
)

data class LatelyInsights(
    val goingWellArea: LifeAreaEntity? = null,
    val goingWellText: String? = null,
    val couldUseLoveArea: LifeAreaEntity? = null,
    val couldUseLoveText: String? = null,
    val smallWinArea: LifeAreaEntity? = null,
    val smallWinText: String? = null
)
