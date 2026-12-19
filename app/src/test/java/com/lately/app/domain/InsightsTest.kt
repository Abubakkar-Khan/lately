package com.lately.app.domain

import com.lately.app.data.local.DayAreaScore
import com.lately.app.domain.model.BucketSize
import com.lately.app.domain.model.DateRange
import com.lately.app.domain.model.RangeKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class InsightsTest {
    private val today = LocalDate.of(2026, 12, 19)

    @Test
    fun rangesCoverTheRightDays() {
        assertEquals(7, Insights.range(RangeKind.Week, today).days)
        assertEquals(30, Insights.range(RangeKind.Month, today).days)
        val year = Insights.range(RangeKind.Year, today)
        assertEquals(LocalDate.of(2026, 1, 1), year.start)
        assertEquals(today, year.end)
    }

    @Test
    fun previousRangeIsDirectlyBeforeAndSameLength() {
        val r = DateRange(LocalDate.of(2026, 12, 13), today)
        val p = Insights.previous(r)
        assertEquals(r.days, p.days)
        assertEquals(r.start.minusDays(1), p.end)
    }

    @Test
    fun bucketSizeFollowsLength() {
        assertEquals(BucketSize.Day, Insights.bucketSize(Insights.range(RangeKind.Month, today)))
        assertEquals(BucketSize.Week, Insights.bucketSize(DateRange(today.minusDays(89), today)))
        assertEquals(BucketSize.Month, Insights.bucketSize(Insights.range(RangeKind.Year, today)))
    }

    @Test
    fun bucketsTileTheRangeWithoutGaps() {
        listOf(7L, 30L, 90L, 400L).forEach { length ->
            val r = DateRange(today.minusDays(length - 1), today)
            val b = Insights.buckets(r, today)
            assertEquals(r.start, b.first().start)
            assertEquals(r.end, b.last().end)
            b.zipWithNext().forEach { (a, c) -> assertEquals(a.end.plusDays(1), c.start) }
            assertTrue(b.last().isCurrent)
        }
        assertEquals(12, Insights.buckets(Insights.range(RangeKind.Year, today), today).size)
    }

    @Test
    fun bucketScoresAverageInsideEachBucket() {
        val r = DateRange(today.minusDays(1), today)
        val rows = listOf(
            DayAreaScore(today.toString(), "a", 2),
            DayAreaScore(today.toString(), "b", 4)
        )
        val scores = Insights.bucketScores(rows, Insights.buckets(r, today))
        assertNull(scores[0].score)
        assertEquals(3f, scores[1].score!!, 0.001f)
    }
}
