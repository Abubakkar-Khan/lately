package com.lately.app.domain

import com.lately.app.data.local.DayAreaScore
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.model.AreaWeek
import com.lately.app.domain.model.DayScore
import com.lately.app.domain.model.Insight
import com.lately.app.domain.model.WeekDot
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

/** Pure functions that turn raw scores into what the screens show. Descriptive, never diagnostic. */
object Insights {
    private val iso = DateTimeFormatter.ISO_LOCAL_DATE

    /** The seven days ending on [today], oldest first. */
    fun lastSevenDays(today: LocalDate): List<LocalDate> =
        (6 downTo 0).map { today.minusDays(it.toLong()) }

    fun scoresOn(rows: List<DayAreaScore>, date: LocalDate): Map<String, Int> {
        val key = date.format(iso)
        return rows.filter { it.dateString == key }.associate { it.areaId to it.score }
    }

    /** Average score per area over [rows]. Areas without any score are missing from the map. */
    fun averages(rows: List<DayAreaScore>): Map<String, Float> =
        rows.groupBy { it.areaId }.mapValues { (_, v) -> v.map { it.score }.average().toFloat() }

    /** Overall average over every area score, or null when nothing was scored. */
    fun overall(scores: Collection<Number>): Float? =
        if (scores.isEmpty()) null else scores.map { it.toFloat() }.average().toFloat()

    fun weekDots(rows: List<DayAreaScore>, today: LocalDate): List<WeekDot> =
        lastSevenDays(today).map { date ->
            val values = scoresOn(rows, date).values
            WeekDot(
                label = date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                average = overall(values),
                isToday = date == today
            )
        }

    fun areaWeek(area: LifeAreaEntity, rows: List<DayAreaScore>, today: LocalDate): AreaWeek {
        val days = lastSevenDays(today).map { date ->
            DayScore(
                dateString = date.format(iso),
                dayLabel = date.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                score = scoresOn(rows, date)[area.id],
                isToday = date == today
            )
        }
        val scored = days.filter { it.score != null }
        if (scored.isEmpty()) {
            return AreaWeek(
                area, days,
                summary = "Nothing here yet this week.",
                highlight = "Check in and it will show up."
            )
        }
        val avg = scored.map { it.score!! }.average()
        val summary = when {
            avg >= 4.2 -> "You've given ${area.name} a lot of time lately."
            avg >= 3.2 -> "${area.name} has had a steady share of your week."
            avg >= 2.2 -> "${area.name} got a little of your time this week."
            else -> "${area.name} has been quiet this week."
        }
        val best = scored.maxBy { it.score!! }
        val highlight = if (scored.map { it.score }.distinct().size == 1) {
            "Pretty even across the days you checked in."
        } else {
            "Most of your time went here on ${best.dayLabel}."
        }
        return AreaWeek(area, days, summary, highlight)
    }

    /** Up to two gentle observations. Needs at least two areas with scores. */
    fun insights(areas: List<LifeAreaEntity>, averages: Map<String, Float>): List<Insight> {
        val rated = areas.filter { averages.containsKey(it.id) }
        if (rated.size < 2) return emptyList()
        val sorted = rated.sortedByDescending { averages.getValue(it.id) }
        val top = sorted.first()
        val bottom = sorted.last()
        if (averages.getValue(top.id) - averages.getValue(bottom.id) < 0.5f) return emptyList()
        return listOf(
            Insight(top.id, "Most of your time", "${top.name} has had the biggest share lately."),
            Insight(bottom.id, "Room for more", "${bottom.name} has been quieter. Only if you want it to be.")
        )
    }

    /** Smile size for the flower face, 0.3 (soft) .. 1 (wide). It never frowns, so no guilt. */
    fun faceCurve(average: Float?): Float =
        if (average == null) 0.3f else (0.3f + 0.7f * ((average - 1f) / 4f)).coerceIn(0.3f, 1f)
}
