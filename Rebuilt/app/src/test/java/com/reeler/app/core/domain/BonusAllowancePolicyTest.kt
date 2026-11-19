package com.reeler.app.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BonusAllowancePolicyTest {

    @Test
    fun missingOrStaleBonusDay_hasZeroVisibleAllowance() {
        assertEquals(0, BonusAllowancePolicy.allowanceForDay(0, storedEpochDay = 0L, currentEpochDay = 20_000L))
        assertEquals(0, BonusAllowancePolicy.allowanceForDay(7, storedEpochDay = 19_999L, currentEpochDay = 20_000L))
    }

    @Test
    fun sameDayBonus_returnsStoredAllowanceIncludingZero() {
        assertEquals(0, BonusAllowancePolicy.allowanceForDay(0, 20_000L, 20_000L))
        assertEquals(5, BonusAllowancePolicy.allowanceForDay(5, 20_000L, 20_000L))
    }

    @Test
    fun addedBonus_accumulatesAndClampsAtZero() {
        assertEquals(8, BonusAllowancePolicy.addAllowance(currentAllowance = 5, adjustment = 3))
        assertEquals(0, BonusAllowancePolicy.addAllowance(currentAllowance = 2, adjustment = -5))
        assertEquals(5, BonusAllowancePolicy.addAllowance(currentAllowance = 0, adjustment = 5))
    }

    @Test
    fun grantAfterDayRollover_startsFromZeroVisibleBonus() {
        val visibleAllowance = BonusAllowancePolicy.allowanceForDay(
            storedAllowance = 5,
            storedEpochDay = 20_000L,
            currentEpochDay = 20_001L,
        )

        assertEquals(0, visibleAllowance)
        assertEquals(3, BonusAllowancePolicy.addAllowance(visibleAllowance, adjustment = 3))
    }

    @Test
    fun bonusRaisesBlockingBoundaryAndIsConsumedByCountProgress() {
        val effectiveLimit = BonusAllowancePolicy.effectiveLimit(configuredLimit = 30, bonusAllowance = 5)

        assertEquals(35, effectiveLimit)
        assertFalse(DailyLimitPolicy.shouldBlock(count = 34, effectiveLimit = effectiveLimit, enforcementEnabled = true))
        assertTrue(DailyLimitPolicy.shouldBlock(count = 35, effectiveLimit = effectiveLimit, enforcementEnabled = true))
    }
}
