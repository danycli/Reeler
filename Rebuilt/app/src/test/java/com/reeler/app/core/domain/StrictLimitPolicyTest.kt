package com.reeler.app.core.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StrictLimitPolicyTest {

    @Test
    fun `allows raising limit while under current limit`() {
        assertTrue(DailyLimitPolicy.canUpdateDailyLimit(currentLimit = 20, nextLimit = 30, count = 10))
    }

    @Test
    fun `rejects raising limit once count reached current limit`() {
        assertFalse(DailyLimitPolicy.canUpdateDailyLimit(currentLimit = 20, nextLimit = 30, count = 20))
    }

    @Test
    fun `allows lowering limit even when reached`() {
        assertTrue(DailyLimitPolicy.canUpdateDailyLimit(currentLimit = 20, nextLimit = 15, count = 20))
    }

    @Test
    fun `rejects out-of-range limits`() {
        assertFalse(DailyLimitPolicy.canUpdateDailyLimit(currentLimit = 20, nextLimit = 0, count = 10))
        assertFalse(DailyLimitPolicy.canUpdateDailyLimit(currentLimit = 20, nextLimit = 121, count = 10))
    }
}
