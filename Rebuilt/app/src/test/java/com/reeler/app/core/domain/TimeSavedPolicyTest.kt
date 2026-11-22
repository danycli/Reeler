package com.reeler.app.core.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeSavedPolicyTest {

    private fun week(counts: List<Int>): WeeklyStatistics {
        val days = counts.mapIndexed { index, count ->
            WeeklyStatisticsDay(LocalDate.of(2026, 11, 16).plusDays(index.toLong()), count)
        }
        return WeeklyStatistics(
            days = days,
            total = days.sumOf { it.count },
            daysUnderLimit = days.count { it.count < 30 },
        )
    }

    @Test
    fun todaySaved_isBaselineMinusCount() {
        val summary = TimeSavedPolicy.calculateTimeSaved(
            todayCount = 10,
            dailyLimit = 20,
            estimatedDailyReels = 50,
            weeklyStats = week(listOf(10, 10, 10, 10, 10, 10, 10)),
        )
        assertEquals(50, summary.baselineDaily)
        assertEquals(40, summary.reelsAvoidedToday)
    }

    @Test
    fun minutesSavedToday_usesFortySecondsPerReel() {
        val summary = TimeSavedPolicy.calculateTimeSaved(
            todayCount = 10,
            dailyLimit = 20,
            estimatedDailyReels = 50,
            weeklyStats = week(listOf(10, 10, 10, 10, 10, 10, 10)),
        )
        assertEquals(27, summary.minutesSavedToday)
        assertEquals(1, summary.focusBlocksToday)
    }

    @Test
    fun weekSaved_sumsEachDayUnderBaseline() {
        val summary = TimeSavedPolicy.calculateTimeSaved(
            todayCount = 10,
            dailyLimit = 20,
            estimatedDailyReels = 50,
            weeklyStats = week(listOf(10, 10, 10, 10, 10, 10, 10)),
        )
        assertEquals(280, summary.reelsAvoidedWeek)
        assertEquals(187, summary.minutesSavedWeek)
    }

    @Test
    fun projectedYearlyHours_usesBaselineMinusLimit() {
        val summary = TimeSavedPolicy.calculateTimeSaved(
            todayCount = 10,
            dailyLimit = 20,
            estimatedDailyReels = 50,
            weeklyStats = week(listOf(10, 10, 10, 10, 10, 10, 10)),
        )
        assertEquals(121.7, summary.projectedHoursSavedPerYear, 0.0001)
    }

    @Test
    fun savedValues_areClampedAtZeroWhenOverBaseline() {
        val summary = TimeSavedPolicy.calculateTimeSaved(
            todayCount = 80,
            dailyLimit = 20,
            estimatedDailyReels = 50,
            weeklyStats = week(listOf(80, 80, 80, 80, 80, 80, 80)),
        )
        assertEquals(0, summary.reelsAvoidedToday)
        assertEquals(0, summary.minutesSavedToday)
        assertEquals(0, summary.reelsAvoidedWeek)
    }
}
