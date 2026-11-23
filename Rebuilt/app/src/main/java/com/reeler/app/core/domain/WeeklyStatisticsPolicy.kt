package com.reeler.app.core.domain

import java.time.LocalDate

data class WeeklyStatisticsDay(
    val date: LocalDate,
    val count: Int,
)

data class WeeklyStatistics(
    val days: List<WeeklyStatisticsDay>,
    val total: Int,
    val daysUnderLimit: Int,
) {
    fun selectedDay(index: Int): WeeklyStatisticsDay? = days.getOrNull(index)
}

/** Pure calculations for the existing today-plus-six-days statistics view. */
object WeeklyStatisticsPolicy {
    const val DAYS_IN_WEEK = 7

    /**
     * [history] is newest first, matching Prefs.history(7); chart points are oldest first.
     * [trackedSince] drops days that predate the app's first use, so a fresh install is not
     * reported as a week of zero-count, under-limit days.
     */
    fun summarize(
        history: List<Pair<LocalDate, Int>>,
        effectiveLimit: Int,
        trackedSince: LocalDate? = null,
    ): WeeklyStatistics {
        val days = history
            .take(DAYS_IN_WEEK)
            .asReversed()
            .filter { (date, _) -> trackedSince == null || !date.isBefore(trackedSince) }
            .map { (date, count) -> WeeklyStatisticsDay(date, count.coerceAtLeast(0)) }

        return WeeklyStatistics(
            days = days,
            total = days.sumOf { it.count },
            // Preserve the home screen's existing behavior: zero-count dates count as under limit.
            daysUnderLimit = days.count { it.count < effectiveLimit },
        )
    }
}
