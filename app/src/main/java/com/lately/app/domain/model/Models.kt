package com.lately.app.domain.model

import androidx.compose.ui.graphics.Color
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity

sealed interface Session {
    data object Loading : Session
    data object SignedOut : Session
    data class Ready(val user: UserEntity) : Session
}

/** What a new area looks like before it is saved. */
data class AreaDraft(
    val id: String,
    val name: String,
    val iconKey: String,
    val hexColor: String
)

/** One petal. [score] is 0 when unrated, otherwise 1..5. */
data class PetalData(
    val area: LifeAreaEntity,
    val score: Int
) {
    val color: Color get() = parseHexColor(area.hexColor)
}

data class WeekDot(
    val label: String,
    val average: Float?, // 1..5, null when no check-in
    val isToday: Boolean
)

data class DayScore(
    val dateString: String,
    val dayLabel: String,
    val score: Int?, // 1..5, null when no check-in
    val isToday: Boolean
)

data class AreaWeek(
    val area: LifeAreaEntity,
    val days: List<DayScore>,
    val summary: String,
    val highlight: String
)

data class Insight(
    val areaId: String,
    val title: String,
    val body: String
)

fun parseHexColor(hex: String): Color = try {
    Color(0xFF000000L or hex.removePrefix("#").toLong(16))
} catch (e: NumberFormatException) {
    Color(0xFFFFD166)
}
