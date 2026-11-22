package com.reeler.app.core.domain

data class TimeSavedSummary(
    val baselineDaily: Int,
    val reelsAvoidedToday: Int,
    val minutesSavedToday: Int,
    val reelsAvoidedWeek: Int,
    val minutesSavedWeek: Int,
    val projectedHoursSavedPerYear: Double,
    val focusBlocksToday: Int,
    val pagesReadableWeek: Int,
    val workoutsWeek: Double,
)

/** "Time saved" metrics (pure, JVM-testable) at ~40 seconds per reel, clamped at zero. */
object TimeSavedPolicy {

    private const val SECONDS_PER_REEL = ReelProjectionsPolicy.SECONDS_PER_REEL

    fun calculateTimeSaved(
        todayCount: Int,
        dailyLimit: Int,
        estimatedDailyReels: Int,
        weeklyStats: WeeklyStatistics,
    ): TimeSavedSummary {
        val baselineDaily = estimatedDailyReels.coerceAtLeast(1)
        val safeToday = todayCount.coerceAtLeast(0)
        val safeLimit = dailyLimit.coerceAtLeast(1)

        val reelsAvoidedToday = (baselineDaily - safeToday).coerceAtLeast(0)
        val minutesSavedToday =
            Math.round(reelsAvoidedToday.toDouble() * SECONDS_PER_REEL / 60.0).toInt()

        val reelsAvoidedWeek = weeklyStats.days.sumOf { day ->
            (baselineDaily - day.count.coerceAtLeast(0)).coerceAtLeast(0)
        }
        val minutesSavedWeek =
            Math.round(reelsAvoidedWeek.toDouble() * SECONDS_PER_REEL / 60.0).toInt()

        val annualReelsAvoided = (baselineDaily - safeLimit).coerceAtLeast(0) * 365
        val projectedHoursSavedPerYear =
            Math.round(annualReelsAvoided.toDouble() * SECONDS_PER_REEL / 3600.0 * 10.0) / 10.0

        return TimeSavedSummary(
            baselineDaily = baselineDaily,
            reelsAvoidedToday = reelsAvoidedToday,
            minutesSavedToday = minutesSavedToday,
            reelsAvoidedWeek = reelsAvoidedWeek,
            minutesSavedWeek = minutesSavedWeek,
            projectedHoursSavedPerYear = projectedHoursSavedPerYear,
            focusBlocksToday = minutesSavedToday / 25,
            pagesReadableWeek = Math.round(minutesSavedWeek * 0.7).toInt(),
            workoutsWeek = Math.round(minutesSavedWeek / 45.0 * 10.0) / 10.0,
        )
    }
}
