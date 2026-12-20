package com.lately.app.domain

import com.lately.app.data.local.DayAreaScore
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.model.AreaRangeDetail
import com.lately.app.domain.model.Bucket
import com.lately.app.domain.model.BucketScore
import com.lately.app.domain.model.BucketSize
import com.lately.app.domain.model.DateRange
import com.lately.app.domain.model.Insight
import com.lately.app.domain.model.RangeKind
import com.lately.app.domain.model.WeekDot
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.abs

/** Pure functions that turn raw scores into what the screens show. Descriptive, never diagnostic. */
object Insights {
    private val iso = DateTimeFormatter.ISO_LOCAL_DATE
    // Built on use so a language change while the app runs is picked up.
    private val dayMonth get() = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
    private val dayMonthYear get() = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())

    // ---- Ranges --------------------------------------------------------

    fun range(kind: RangeKind, today: LocalDate, custom: DateRange? = null): DateRange = when (kind) {
        RangeKind.Week -> DateRange(today.minusDays(6), today)
        RangeKind.Month -> DateRange(today.minusDays(29), today)
        RangeKind.Year -> DateRange(today.withDayOfMonth(1).minusMonths(11), today)
        RangeKind.Custom -> custom ?: DateRange(today.minusDays(6), today)
    }

    /** The same number of days, directly before [r]. */
    fun previous(r: DateRange): DateRange =
        DateRange(r.start.minusDays(r.days.toLong()), r.start.minusDays(1))

    fun rangeLabel(kind: RangeKind, r: DateRange): String = when (kind) {
        RangeKind.Week -> "Last 7 days"
        RangeKind.Month -> "Last 30 days"
        RangeKind.Year -> "Last 12 months"
        RangeKind.Custom -> "${r.start.format(dayMonth)} - ${r.end.format(dayMonthYear)}"
    }

    fun periodWord(kind: RangeKind): String = when (kind) {
        RangeKind.Week -> "week"
        RangeKind.Month -> "30 days"
        RangeKind.Year -> "year"
        RangeKind.Custom -> "period"
    }

    fun bucketSize(r: DateRange): BucketSize = when {
        r.days <= 31 -> BucketSize.Day
        r.days <= 120 -> BucketSize.Week
        else -> BucketSize.Month
    }

    /** Splits [r] into chart buckets: days up to a month, weeks up to ~4 months, then months. */
    fun buckets(r: DateRange, today: LocalDate): List<Bucket> {
        fun current(s: LocalDate, e: LocalDate) = !today.isBefore(s) && !today.isAfter(e)
        return when (bucketSize(r)) {
            BucketSize.Day -> (0 until r.days).map { offset ->
                val d = r.start.plusDays(offset.toLong())
                val label = if (r.days <= 7) {
                    d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())
                } else {
                    d.dayOfMonth.toString()
                }
                Bucket(d, d, label, d == today)
            }

            BucketSize.Week -> generateSequence(r.start) { it.plusDays(7) }
                .takeWhile { !it.isAfter(r.end) }
                .map { s ->
                    val e = minOf(s.plusDays(6), r.end)
                    Bucket(s, e, s.format(dayMonth), current(s, e))
                }
                .toList()

            BucketSize.Month -> generateSequence(YearMonth.from(r.start)) { it.plusMonths(1) }
                .takeWhile { !it.isAfter(YearMonth.from(r.end)) }
                .map { m ->
                    val s = maxOf(m.atDay(1), r.start)
                    val e = minOf(m.atEndOfMonth(), r.end)
                    Bucket(s, e, m.month.getDisplayName(TextStyle.SHORT, Locale.getDefault()), current(s, e))
                }
                .toList()
        }
    }

    /** Average of all [rows] that fall inside each bucket. */
    fun bucketScores(rows: List<DayAreaScore>, buckets: List<Bucket>): List<BucketScore> {
        val byDate = rows.groupBy { LocalDate.parse(it.dateString) }
        return buckets.map { b ->
            val values = byDate.filterKeys { !it.isBefore(b.start) && !it.isAfter(b.end) }
                .values.flatten().map { it.score }
            BucketScore(b.label, overall(values), b.isCurrent)
        }
    }

    fun inRange(rows: List<DayAreaScore>, r: DateRange): List<DayAreaScore> {
        val s = r.start.format(iso)
        val e = r.end.format(iso)
        return rows.filter { it.dateString in s..e }
    }

    // ---- Today ---------------------------------------------------------

    /** The seven days ending on [today], oldest first. */
    fun lastSevenDays(today: LocalDate): List<LocalDate> =
        (6 downTo 0).map { today.minusDays(it.toLong()) }

    fun scoresOn(rows: List<DayAreaScore>, date: LocalDate): Map<String, Int> {
        val key = date.format(iso)
        return rows.filter { it.dateString == key }.associate { it.areaId to it.score }
    }

    fun weekDots(rows: List<DayAreaScore>, today: LocalDate): List<WeekDot> =
        lastSevenDays(today).map { date ->
            WeekDot(
                label = date.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.getDefault()),
                average = overall(scoresOn(rows, date).values),
                isToday = date == today
            )
        }

    // ---- Summaries -----------------------------------------------------

    /** Average score per area over [rows]. Areas without any score are missing from the map. */
    fun averages(rows: List<DayAreaScore>): Map<String, Float> =
        rows.groupBy { it.areaId }.mapValues { (_, v) -> v.map { it.score }.average().toFloat() }

    /** Overall average, or null when nothing was scored. */
    fun overall(scores: Collection<Number>): Float? =
        if (scores.isEmpty()) null else scores.map { it.toFloat() }.average().toFloat()

    fun areaDetail(
        area: LifeAreaEntity,
        areaRows: List<DayAreaScore>,
        kind: RangeKind,
        r: DateRange,
        today: LocalDate
    ): AreaRangeDetail {
        val buckets = buckets(r, today)
        val scores = bucketScores(areaRows, buckets)
        val label = rangeLabel(kind, r)
        val avg = overall(areaRows.map { it.score })
            ?: return AreaRangeDetail(area, label, scores, "Nothing here yet.", "Check in and it will show up.", null)
        val summary = when {
            avg >= 4.2f -> "You've given ${area.name} a lot of time."
            avg >= 3.2f -> "${area.name} has had a steady share."
            avg >= 2.2f -> "${area.name} got a little of your time."
            else -> "${area.name} has been quiet."
        }
        val scored = buckets.zip(scores).filter { it.second.score != null }
        val highlight = if (scored.map { it.second.score }.distinct().size <= 1) {
            "Pretty even across the times you checked in."
        } else {
            val best = scored.maxBy { it.second.score!! }.first
            when (bucketSize(r)) {
                BucketSize.Day -> if (r.days <= 7) {
                    "Most of your time went here on ${best.label}."
                } else {
                    "Most of your time went here around ${best.start.format(dayMonth)}."
                }
                BucketSize.Week -> "Most of your time went here the week of ${best.label}."
                BucketSize.Month -> "Most of your time went here in ${best.label}."
            }
        }
        return AreaRangeDetail(area, label, scores, summary, highlight, goalNote(area, avg))
    }

    /** Plain words on how an area's average sits against the person's own aim. */
    fun goalNote(area: LifeAreaEntity, average: Float): String? {
        if (area.goal <= 0) return null
        val gap = average - area.goal
        return when {
            gap <= -0.7f -> "A bit under your aim of ${area.goal}."
            gap >= 0.7f -> "Above your aim of ${area.goal}."
            else -> "Right around your aim of ${area.goal}."
        }
    }

    /** Up to three gentle observations. */
    fun insights(
        areas: List<LifeAreaEntity>,
        averages: Map<String, Float>,
        previous: Map<String, Float>,
        periodWord: String
    ): List<Insight> {
        val result = mutableListOf<Insight>()
        val rated = areas.filter { averages.containsKey(it.id) }
        if (rated.size >= 2) {
            val sorted = rated.sortedByDescending { averages.getValue(it.id) }
            val top = sorted.first()
            val bottom = sorted.last()
            if (averages.getValue(top.id) - averages.getValue(bottom.id) >= 0.5f) {
                result += Insight(top.id, "Most of your time", "${top.name} has had the biggest share.")
                result += Insight(bottom.id, "Room for more", "${bottom.name} has been quieter. Only if you want it to be.")
            }
        }
        val change = rated
            .filter { previous.containsKey(it.id) }
            .maxByOrNull { abs(averages.getValue(it.id) - previous.getValue(it.id)) }
        if (change != null) {
            val delta = averages.getValue(change.id) - previous.getValue(change.id)
            if (abs(delta) >= 0.6f) {
                result += if (delta > 0) {
                    Insight(change.id, "On the rise", "${change.name} got more of your time than the previous $periodWord.")
                } else {
                    Insight(change.id, "Shifting", "${change.name} got less of your time than the previous $periodWord.")
                }
            }
        }
        return result
    }

    /** Moods picked in the range, most frequent first. */
    fun topMoods(rows: List<com.lately.app.data.local.DayMood>): List<Pair<Mood, Int>> =
        rows.mapNotNull { Mood.fromKey(it.mood) }
            .groupingBy { it }.eachCount()
            .entries.sortedByDescending { it.value }
            .map { it.key to it.value }

    /** The days of [month] as calendar cells, with what was recorded on each. */
    fun calendarDays(
        month: YearMonth,
        scoreRows: List<DayAreaScore>,
        checkIns: List<com.lately.app.data.model.DailyCheckInEntity>
    ): List<com.lately.app.domain.model.CalendarDay> {
        val byDate = checkIns.associateBy { it.dateString }
        val scoresByDate = scoreRows.groupBy { it.dateString }
        return (1..month.lengthOfMonth()).map { d ->
            val date = month.atDay(d)
            val key = date.format(iso)
            val checkIn = byDate[key]
            com.lately.app.domain.model.CalendarDay(
                date = date,
                mood = Mood.fromKey(checkIn?.mood),
                average = overall(scoresByDate[key].orEmpty().map { it.score }),
                checkedIn = checkIn != null,
                hasNote = checkIn?.note?.isNotBlank() == true
            )
        }
    }
}