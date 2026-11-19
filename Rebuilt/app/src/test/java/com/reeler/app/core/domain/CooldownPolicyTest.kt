package com.reeler.app.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CooldownPolicyTest {

    @Test
    fun cooldownNotStarted_isInactive() {
        assertFalse(CooldownPolicy.isUnlocked(nowMillis = 0L, unlockedUntilMillis = 0L))
        assertFalse(CooldownPolicy.isUnlocked(nowMillis = 1_000L, unlockedUntilMillis = 0L))
    }

    @Test
    fun unlockForDuration_setsExpectedExpiryAndIsActiveBeforeIt() {
        val unlockedUntil = CooldownPolicy.unlockUntil(nowMillis = 1_000L, durationMillis = 900_000L)

        assertEquals(901_000L, unlockedUntil)
        assertTrue(CooldownPolicy.isUnlocked(nowMillis = unlockedUntil - 1L, unlockedUntilMillis = unlockedUntil))
    }

    @Test
    fun cooldownExpiresAtExactTimestamp() {
        val unlockedUntil = CooldownPolicy.unlockUntil(nowMillis = 1_000L, durationMillis = 900_000L)

        assertFalse(CooldownPolicy.isUnlocked(nowMillis = unlockedUntil, unlockedUntilMillis = unlockedUntil))
        assertFalse(CooldownPolicy.isUnlocked(nowMillis = unlockedUntil + 1L, unlockedUntilMillis = unlockedUntil))
    }

    @Test
    fun zeroDuration_isImmediatelyInactive() {
        val unlockedUntil = CooldownPolicy.unlockUntil(nowMillis = 5_000L, durationMillis = 0L)

        assertEquals(5_000L, unlockedUntil)
        assertFalse(CooldownPolicy.isUnlocked(nowMillis = 5_000L, unlockedUntilMillis = unlockedUntil))
    }
}
