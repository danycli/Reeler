package com.reeler.app.core.domain

import java.time.LocalDate

data class WeeklyGoalDayProgress(
    val date: LocalDate,
    val dailyCount: Int,
    val cumulativeCount: Int,
    val targetPace: Int,
    val goalPct: Int,
    val onTrack: Boolean,
)

data class WeeklyGoalProgress(
    val weeklyGoal: Int,
    val totalCount: Int,
    val remainingBudget: Int,
    val goalUsedPct: Int,
    val onTrackForWeek: Boolean,
    val days: List<WeeklyGoalDayProgress>,
)

data class ChartScale(val maxScale: Int, val midScale: Int)

/** Weekly-goal progress, chart-scale, and streak-celebration rules (pure, JVM-testable). */
object WeeklyGoalPolicy {

    /** Builds cumulative progress toward `weeklyGoal = dailyLimit * dayCount`. */
    fun calculateWeeklyGoalProgress(
        statistics: WeeklyStatistics,
        dailyLimit: Int,
    ): WeeklyGoalProgress {
        val safeLimit = dailyLimit.coerceAtLeast(1)
        val dayCount = statistics.days.size.coerceAtLeast(1)
        val weeklyGoal = safeLimit * dayCount
        var runningTotal = 0
        val days = statistics.days.mapIndexed { index, day ->
            runningTotal += day.count
            val targetPace = safeLimit * (index + 1)
            WeeklyGoalDayProgress(
                date = day.date,
                dailyCount = day.count,
                cumulativeCount = runningTotal,
                targetPace = targetPace,
                goalPct = Math.round(runningTotal.toDouble() / weeklyGoal * 100.0).toInt(),
                onTrack = runningTotal <= targetPace,
            )
        }
        return WeeklyGoalProgress(
            weeklyGoal = weeklyGoal,
            totalCount = runningTotal,
            remainingBudget = weeklyGoal - runningTotal,
            goalUsedPct = Math.round(runningTotal.toDouble() / weeklyGoal * 100.0).toInt(),
            onTrackForWeek = runningTotal <= weeklyGoal,
            days = days,
        )
    }

    /** Even-integer Y-axis ceiling with ~15% headroom above the peak/threshold. */
    fun computeChartScale(values: List<Int>, threshold: Int = 0): ChartScale {
        val peak = maxOf(threshold, values.maxOrNull() ?: 0, 1)
        val withHeadroom = Math.ceil(peak * 1.15).toInt()
        val maxScale = maxOf(4, if (withHeadroom % 2 == 0) withHeadroom else withHeadroom + 1)
        return ChartScale(maxScale = maxScale, midScale = maxScale / 2)
    }

    fun isFullWeekUnderLimit(statistics: WeeklyStatistics): Boolean =
        statistics.days.size >= WeeklyStatisticsPolicy.DAYS_IN_WEEK &&
            statistics.daysUnderLimit == statistics.days.size

    /** Fires at most once per local epoch day. */
    fun shouldTriggerWeeklyCelebration(
        statistics: WeeklyStatistics,
        lastCelebratedEpochDay: Long,
        currentEpochDay: Long,
    ): Boolean = isFullWeekUnderLimit(statistics) && lastCelebratedEpochDay != currentEpochDay
}
