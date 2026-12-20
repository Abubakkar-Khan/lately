package com.lately.app.domain.model

import androidx.compose.ui.graphics.Color
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.data.model.UserEntity
import java.time.LocalDate
import java.time.temporal.ChronoUnit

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

/** One petal. [score] is 0 when unrated, otherwise 1..5 (averages are rounded). */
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

enum class RangeKind(val label: String) {
    Week("Week"),
    Month("Month"),
    Year("Year"),
    Custom("Custom")
}

/** Inclusive on both ends. */
data class DateRange(val start: LocalDate, val end: LocalDate) {
    val days: Int get() = (ChronoUnit.DAYS.between(start, end) + 1).toInt()
}

enum class BucketSize { Day, Week, Month }

data class Bucket(
    val start: LocalDate,
    val end: LocalDate,
    val label: String,
    val isCurrent: Boolean
)

data class BucketScore(
    val label: String,
    val score: Float?, // average 1..5, null when nothing was scored
    val isCurrent: Boolean
)

data class AreaRangeDetail(
    val area: LifeAreaEntity,
    val rangeLabel: String,
    val buckets: List<BucketScore>,
    val summary: String,
    val highlight: String,
    /** How the average compares with the person's own aim for this area, if they set one. */
    val goalNote: String? = null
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

/** One cell of the month calendar. */
data class CalendarDay(
    val date: LocalDate,
    val mood: com.lately.app.domain.Mood?,
    val average: Float?,   // 1..5 over the areas scored that day
    val checkedIn: Boolean,
    val hasNote: Boolean
)

/** Everything recorded on one day, for the day sheet. */
data class DayDetail(
    val date: LocalDate,
    val mood: com.lately.app.domain.Mood?,
    val strength: com.lately.app.domain.Strength,
    val contexts: Set<com.lately.app.domain.MoodContext>,
    val note: String,
    val scores: List<Pair<LifeAreaEntity, Int>>
)