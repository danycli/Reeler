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

    /** [history] is newest first, matching Prefs.history(7); chart points are oldest first. */
    fun summarize(history: List<Pair<LocalDate, Int>>, effectiveLimit: Int): WeeklyStatistics {
        val days = history
            .take(DAYS_IN_WEEK)
            .asReversed()
            .map { (date, count) -> WeeklyStatisticsDay(date, count.coerceAtLeast(0)) }

        return WeeklyStatistics(
            days = days,
            total = days.sumOf { it.count },
            // Preserve the home screen's existing behavior: zero-count dates count as under limit.
            daysUnderLimit = days.count { it.count < effectiveLimit },
        )
    }
}
