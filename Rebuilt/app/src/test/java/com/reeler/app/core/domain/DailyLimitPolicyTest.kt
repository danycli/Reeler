package com.reeler.app.core.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyLimitPolicyTest {

    @Test
    fun zeroCount_isBelowDailyLimit() {
        assertFalse(DailyLimitPolicy.shouldBlock(count = 0, effectiveLimit = 30, enforcementEnabled = true))
    }

    @Test
    fun countBelowDailyLimit_doesNotBlock() {
        assertFalse(DailyLimitPolicy.shouldBlock(count = 29, effectiveLimit = 30, enforcementEnabled = true))
    }

    @Test
    fun countExactlyAtDailyLimit_blocks() {
        assertTrue(DailyLimitPolicy.shouldBlock(count = 30, effectiveLimit = 30, enforcementEnabled = true))
    }

    @Test
    fun countAboveDailyLimit_blocks() {
        assertTrue(DailyLimitPolicy.shouldBlock(count = 31, effectiveLimit = 30, enforcementEnabled = true))
    }

    @Test
    fun thresholdBoundaries_workForDifferentLimitValues() {
        listOf(1, 30, 120, 200).forEach { limit ->
            assertFalse("count below $limit", DailyLimitPolicy.shouldBlock(limit - 1, limit, true))
            assertTrue("count at $limit", DailyLimitPolicy.shouldBlock(limit, limit, true))
            assertTrue("count above $limit", DailyLimitPolicy.shouldBlock(limit + 1, limit, true))
        }
    }

    @Test
    fun enforcementDisabled_doesNotBlockAtOrAboveLimit() {
        assertFalse(DailyLimitPolicy.shouldBlock(count = 30, effectiveLimit = 30, enforcementEnabled = false))
        assertFalse(DailyLimitPolicy.shouldBlock(count = 31, effectiveLimit = 30, enforcementEnabled = false))
    }
}
