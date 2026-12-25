package com.reeler.app.core.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WeeklyStatisticsPolicyTest {
    private val today = LocalDate.of(2026, 11, 20)

    @Test
    fun summarize_reversesNewestFirstHistoryAndCalculatesExistingTotals() {
        val history = (0L..6L).map { offset ->
            today.minusDays(offset) to (offset.toInt() * 5)
        }

        val result = WeeklyStatisticsPolicy.summarize(history, effectiveLimit = 20)

        assertEquals((6L downTo 0L).map(today::minusDays), result.days.map { it.date })
        assertEquals(listOf(30, 25, 20, 15, 10, 5, 0), result.days.map { it.count })
        assertEquals(105, result.total)
        assertEquals(4, result.daysUnderLimit)
    }

    @Test
    fun summarize_keepsEmptyHistoryEmptyAndSelectionOutOfRangeIsNull() {
        val result = WeeklyStatisticsPolicy.summarize(emptyList(), effectiveLimit = 30)

        assertEquals(0, result.total)
        assertEquals(0, result.daysUnderLimit)
        assertNull(result.selectedDay(0))
        assertNull(result.selectedDay(-1))
    }

    @Test
    fun summarize_dropsDaysBeforeTrackedSinceSoAFreshInstallHasNoFakeWeek() {
        val history = (0L..6L).map { offset -> today.minusDays(offset) to 0 }

        val result = WeeklyStatisticsPolicy.summarize(
            history,
            effectiveLimit = 30,
            trackedSince = today,
        )

        assertEquals(1, result.days.size)
        assertEquals(today, result.days.single().date)
        assertEquals(0, result.total)
        assertEquals(1, result.daysUnderLimit)
    }

    @Test
    fun summarize_usesAtMostSevenDaysAndCountsZeroDaysUnderPositiveLimit() {
        val history = (0L..7L).map { offset -> today.minusDays(offset) to 0 }

        val result = WeeklyStatisticsPolicy.summarize(history, effectiveLimit = 1)

        assertEquals(7, result.days.size)
        assertEquals(7, result.daysUnderLimit)
        assertEquals(today.minusDays(6), result.days.first().date)
        assertEquals(today, result.days.last().date)
    }

    @Test
    fun aPastDayIsJudgedByTheLimitItHad() {
        val today = LocalDate.of(2026, 12, 25)
        val history = listOf(today to 10, today.minusDays(1) to 30)

        val raisedSince = WeeklyStatisticsPolicy.summarize(history, effectiveLimit = 60) {
            if (it == today) null else 30
        }

        assertEquals(1, raisedSince.daysUnderLimit)
        assertEquals(30, raisedSince.days.first().limit)
    }
}
