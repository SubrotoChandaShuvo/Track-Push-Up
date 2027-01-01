package com.pushuptracker.domain.model

import com.pushuptracker.data.local.model.DayTotal
import java.time.LocalDate
import kotlin.math.ceil
import kotlin.math.roundToInt

enum class ChartRange(val label: String, val shortLabel: String) {
    LAST_7_DAYS("Last 7 days", "7D"),
    LAST_30_DAYS("Last 30 days", "30D"),
    ALL_TIME("All time", "All")
}

data class BarChartPoint(
    val localDate: String,
    val totalReps: Int,
    val isToday: Boolean,
    val isBestDay: Boolean
)

data class ChartSummary(
    val totalReps: Int = 0,
    val dailyAverage: Double = 0.0,
    val bestDay: BarChartPoint? = null
)

data class HistoryChartData(
    val points: List<BarChartPoint> = emptyList(),
    val summary: ChartSummary = ChartSummary(),
    val maxY: Int = 20
)

object ChartBuilder {

    /**
     * Builds a continuous day-by-day timeline filling missing days with zero reps.
     *
     * @param dayTotals Aggregated rows from Room (already grouped by local_date).
     * @param range Selected timeline window.
     * @param today Reference local date (injectable for deterministic unit tests).
     */
    fun buildChartData(
        dayTotals: List<DayTotal>,
        range: ChartRange,
        today: LocalDate = LocalDate.now()
    ): HistoryChartData {
        val totalsByDate = dayTotals.associate { it.localDate to it.totalReps }
        val todayIso = DateFormatters.toIsoDate(today)

        val startDate: LocalDate = when (range) {
            ChartRange.LAST_7_DAYS -> today.minusDays(6)
            ChartRange.LAST_30_DAYS -> today.minusDays(29)
            ChartRange.ALL_TIME -> {
                val earliest = dayTotals
                    .mapNotNull { runCatching { DateFormatters.parseIsoDate(it.localDate) }.getOrNull() }
                    .minOrNull()
                    ?: return HistoryChartData(
                        points = emptyList(),
                        summary = ChartSummary(),
                        maxY = 20
                    )
                if (earliest.isAfter(today)) today else earliest
            }
        }

        val rawPoints = mutableListOf<BarChartPoint>()
        var cursor = startDate
        while (!cursor.isAfter(today)) {
            val iso = DateFormatters.toIsoDate(cursor)
            rawPoints.add(
                BarChartPoint(
                    localDate = iso,
                    totalReps = totalsByDate[iso] ?: 0,
                    isToday = iso == todayIso,
                    isBestDay = false
                )
            )
            cursor = cursor.plusDays(1)
        }

        val totalReps = rawPoints.sumOf { it.totalReps }
        val dailyAvg = if (rawPoints.isNotEmpty()) {
            ((totalReps.toDouble() / rawPoints.size) * 10.0).roundToInt() / 10.0
        } else {
            0.0
        }

        val maxReps = rawPoints.maxOfOrNull { it.totalReps } ?: 0
        val bestIndex = if (maxReps > 0) {
            rawPoints.indexOfLast { it.totalReps == maxReps }
        } else {
            -1
        }

        val finalPoints = rawPoints.mapIndexed { index, point ->
            if (index == bestIndex) point.copy(isBestDay = true) else point
        }
        val bestDay = if (bestIndex >= 0) finalPoints[bestIndex] else null

        val maxY = computeNiceMaxY(maxReps)

        return HistoryChartData(
            points = finalPoints,
            summary = ChartSummary(
                totalReps = totalReps,
                dailyAverage = dailyAvg,
                bestDay = bestDay
            ),
            maxY = maxY
        )
    }

    private fun computeNiceMaxY(maxReps: Int): Int {
        if (maxReps <= 0) return 20
        val step = when {
            maxReps <= 40 -> 10
            maxReps <= 120 -> 20
            maxReps <= 300 -> 50
            else -> 100
        }
        return ceil(maxReps.toDouble() / step).toInt() * step
    }

    fun formatCompactAxisLabel(isoDate: String, today: LocalDate = LocalDate.now()): String {
        val date = runCatching { DateFormatters.parseIsoDate(isoDate) }.getOrNull() ?: return isoDate
        return when (date) {
            today -> "Today"
            else -> "${date.monthValue}/${date.dayOfMonth}"
        }
    }
}

