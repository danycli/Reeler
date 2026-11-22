package com.reeler.app.core.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WeeklyGoalPolicyTest {

    private fun week(counts: List<Int>, limit: Int): WeeklyStatistics {
        val days = counts.mapIndexed { index, count ->
            WeeklyStatisticsDay(LocalDate.of(2026, 11, 16).plusDays(index.toLong()), count)
        }
        return WeeklyStatistics(
            days = days,
            total = days.sumOf { it.count },
            daysUnderLimit = days.count { it.count < limit },
        )
    }

    @Test
    fun weeklyGoal_isLimitTimesDayCount() {
        val progress = WeeklyGoalPolicy.calculateWeeklyGoalProgress(
            week(listOf(10, 10, 10, 10, 10, 10, 10), 20),
            20,
        )
        assertEquals(140, progress.weeklyGoal)
        assertEquals(70, progress.totalCount)
        assertEquals(70, progress.remainingBudget)
        assertTrue(progress.onTrackForWeek)
    }

    @Test
    fun cumulativeCountsAccumulate() {
        val progress = WeeklyGoalPolicy.calculateWeeklyGoalProgress(week(listOf(5, 15, 25), 20), 20)
        assertEquals(listOf(5, 20, 45), progress.days.map { it.cumulativeCount })
    }

    @Test
    fun onTrackComparesAgainstTargetPace() {
        val progress = WeeklyGoalPolicy.calculateWeeklyGoalProgress(week(listOf(25, 0, 0), 20), 20)
        assertFalse(progress.days[0].onTrack)
        assertTrue(progress.days[1].onTrack)
    }

    @Test
    fun chartScale_isEvenAndHasHeadroom() {
        val scale = WeeklyGoalPolicy.computeChartScale(listOf(10, 20, 30), threshold = 40)
        assertTrue(scale.maxScale % 2 == 0)
        assertTrue(scale.maxScale >= 40)
        assertEquals(scale.maxScale / 2, scale.midScale)
    }

    @Test
    fun chartScale_clampsTinyAndNegativeValues() {
        val scale = WeeklyGoalPolicy.computeChartScale(listOf(0, -5), threshold = 0)
        assertEquals(4, scale.maxScale)
        assertEquals(2, scale.midScale)
    }

    @Test
    fun fullWeekUnderLimit_triggersCelebrationOncePerDay() {
        val stats = week(listOf(1, 1, 1, 1, 1, 1, 1), 20)
        assertTrue(WeeklyGoalPolicy.isFullWeekUnderLimit(stats))
        assertTrue(
            WeeklyGoalPolicy.shouldTriggerWeeklyCelebration(
                stats,
                lastCelebratedEpochDay = 10,
                currentEpochDay = 11,
            ),
        )
        assertFalse(
            WeeklyGoalPolicy.shouldTriggerWeeklyCelebration(
                stats,
                lastCelebratedEpochDay = 11,
                currentEpochDay = 11,
            ),
        )
    }

    @Test
    fun incompleteWeek_doesNotTriggerCelebration() {
        val stats = week(listOf(1, 1, 1), 20)
        assertFalse(WeeklyGoalPolicy.isFullWeekUnderLimit(stats))
        assertFalse(WeeklyGoalPolicy.shouldTriggerWeeklyCelebration(stats, 0L, 1L))
    }
}
