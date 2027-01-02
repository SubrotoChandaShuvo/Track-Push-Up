package com.pushuptracker.domain

import com.pushuptracker.data.local.entity.PushUpEntryEntity
import com.pushuptracker.data.local.model.DayTotal
import com.pushuptracker.domain.model.ChartBuilder
import com.pushuptracker.domain.model.ChartRange
import com.pushuptracker.domain.model.PushUpStats
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ChartBuilderTest {

    private val today = LocalDate.of(2027, 1, 1)

    @Test
    fun buildChartData_last7Days_fillsZeroDaysAndHighlightsTodayAndBest() {
        val totals = listOf(
            DayTotal(localDate = "2027-01-01", totalReps = 50, entryCount = 2),
            DayTotal(localDate = "2026-12-29", totalReps = 80, entryCount = 3),
            DayTotal(localDate = "2026-12-26", totalReps = 10, entryCount = 1)
        )

        val chart = ChartBuilder.buildChartData(totals, ChartRange.LAST_7_DAYS, today)

        assertEquals(7, chart.points.size)
        assertEquals("2026-12-26", chart.points.first().localDate)
        assertEquals("2027-01-01", chart.points.last().localDate)

        // Zero-gap days verified
        assertEquals(0, chart.points.first { it.localDate == "2026-12-27" }.totalReps)
        assertEquals(0, chart.points.first { it.localDate == "2026-12-28" }.totalReps)
        assertEquals(0, chart.points.first { it.localDate == "2026-12-30" }.totalReps)
        assertEquals(0, chart.points.first { it.localDate == "2026-12-31" }.totalReps)

        // Highlights
        assertTrue(chart.points.last().isToday)
        assertTrue(chart.points.first { it.localDate == "2026-12-29" }.isBestDay)

        // Summary: total = 140, avg = 140 / 7 = 20.0, best = 80
        assertEquals(140, chart.summary.totalReps)
        assertEquals(20.0, chart.summary.dailyAverage, 0.001)
        assertNotNull(chart.summary.bestDay)
        assertEquals("2026-12-29", chart.summary.bestDay?.localDate)
        assertEquals(80, chart.summary.bestDay?.totalReps)
    }

    @Test
    fun buildChartData_last30Days_generates30ContinuousPoints() {
        val totals = listOf(
            DayTotal(localDate = "2027-01-01", totalReps = 30, entryCount = 1)
        )

        val chart = ChartBuilder.buildChartData(totals, ChartRange.LAST_30_DAYS, today)

        assertEquals(30, chart.points.size)
        assertEquals("2026-12-03", chart.points.first().localDate)
        assertEquals("2027-01-01", chart.points.last().localDate)
        assertEquals(30, chart.summary.totalReps)
        assertEquals(1.0, chart.summary.dailyAverage, 0.001)
    }

    @Test
    fun buildChartData_allTime_emptyReturnsEmptyPoints() {
        val chart = ChartBuilder.buildChartData(emptyList(), ChartRange.ALL_TIME, today)

        assertTrue(chart.points.isEmpty())
        assertEquals(0, chart.summary.totalReps)
        assertEquals(0.0, chart.summary.dailyAverage, 0.001)
        assertNull(chart.summary.bestDay)
    }

    @Test
    fun buildChartData_withTypeFilter_treatsOtherTypesDaysAsZero() {
        val entries = listOf(
            PushUpEntryEntity(id = 1, typeId = 1, reps = 20, localDate = "2027-01-01", timestampMillis = 1000L),
            PushUpEntryEntity(id = 2, typeId = 2, reps = 35, localDate = "2026-12-31", timestampMillis = 2000L),
            PushUpEntryEntity(id = 3, typeId = 1, reps = 15, localDate = "2026-12-28", timestampMillis = 3000L)
        )

        // Filter to typeId = 1 only
        val type1DayTotals = PushUpStats.calculateDayTotals(entries.filter { it.typeId == 1L })
        val chart = ChartBuilder.buildChartData(type1DayTotals, ChartRange.LAST_7_DAYS, today)

        assertEquals(7, chart.points.size)
        assertEquals(35, chart.summary.totalReps)
        assertEquals(5.0, chart.summary.dailyAverage, 0.001)
        assertEquals(0, chart.points.first { it.localDate == "2026-12-31" }.totalReps)
        assertEquals(20, chart.points.first { it.localDate == "2027-01-01" }.totalReps)
        assertEquals(15, chart.points.first { it.localDate == "2026-12-28" }.totalReps)
    }

    @Test
    fun buildChartData_allZeroRange_hasNullBestDay() {
        val totals = listOf(
            DayTotal(localDate = "2026-11-01", totalReps = 50, entryCount = 1)
        )
        val chart = ChartBuilder.buildChartData(totals, ChartRange.LAST_7_DAYS, today)

        assertEquals(7, chart.points.size)
        assertEquals(0, chart.summary.totalReps)
        assertEquals(0.0, chart.summary.dailyAverage, 0.001)
        assertNull(chart.summary.bestDay)
    }
}

