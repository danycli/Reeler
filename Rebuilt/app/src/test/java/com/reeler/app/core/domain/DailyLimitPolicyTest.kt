package com.reeler.app.core.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyLimitPolicyTest {

    @Test
    fun zeroCount_isBelowDailyLimit() {
        assertFalse(DailyLimitPolicy.shouldBlock(count = 0, dailyLimit = 30))
    }

    @Test
    fun countBelowDailyLimit_doesNotBlock() {
        assertFalse(DailyLimitPolicy.shouldBlock(count = 29, dailyLimit = 30))
    }

    @Test
    fun countExactlyAtDailyLimit_blocks() {
        assertTrue(DailyLimitPolicy.shouldBlock(count = 30, dailyLimit = 30))
    }

    @Test
    fun countAboveDailyLimit_blocks() {
        assertTrue(DailyLimitPolicy.shouldBlock(count = 31, dailyLimit = 30))
    }

    @Test
    fun thresholdBoundaries_workForDifferentLimitValues() {
        listOf(1, 30, 120, 200).forEach { limit ->
            assertFalse("count below $limit", DailyLimitPolicy.shouldBlock(limit - 1, limit))
            assertTrue("count at $limit", DailyLimitPolicy.shouldBlock(limit, limit))
            assertTrue("count above $limit", DailyLimitPolicy.shouldBlock(limit + 1, limit))
        }
    }

    @Test
    fun nonPositiveLimit_isTreatedAsOne() {
        assertFalse(DailyLimitPolicy.shouldBlock(count = 0, dailyLimit = 0))
        assertTrue(DailyLimitPolicy.shouldBlock(count = 1, dailyLimit = 0))
    }
}
