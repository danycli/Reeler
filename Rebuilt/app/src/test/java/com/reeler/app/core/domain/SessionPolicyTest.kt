package com.reeler.app.core.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionPolicyTest {

    @Test
    fun normalSection_neverShowsPillOrCloses() {
        val decision = SessionPolicy.decide(
            count = 99,
            dailyLimit = 20,
            appEnabled = true,
            section = AppSection.NORMAL,
        )
        assertFalse(decision.showFloatingPill)
        assertFalse(decision.shouldCloseShortVideo)
        assertTrue(decision.canUseNormalSections)
    }

    @Test
    fun shortVideoUnderLimit_showsPill() {
        val decision = SessionPolicy.decide(
            count = 5,
            dailyLimit = 20,
            appEnabled = true,
            section = AppSection.SHORT_VIDEO,
        )
        assertTrue(decision.showFloatingPill)
        assertFalse(decision.shouldCloseShortVideo)
        assertTrue(decision.canUseNormalSections)
    }

    @Test
    fun shortVideoAtLimit_closesButKeepsNormalUse() {
        val decision = SessionPolicy.decide(
            count = 20,
            dailyLimit = 20,
            appEnabled = true,
            section = AppSection.SHORT_VIDEO,
        )
        assertFalse(decision.showFloatingPill)
        assertTrue(decision.shouldCloseShortVideo)
        assertTrue(decision.canUseNormalSections)
    }

    @Test
    fun disabledApp_neverShowsPillOrCloses() {
        val decision = SessionPolicy.decide(
            count = 99,
            dailyLimit = 20,
            appEnabled = false,
            section = AppSection.SHORT_VIDEO,
        )
        assertFalse(decision.showFloatingPill)
        assertFalse(decision.shouldCloseShortVideo)
        assertTrue(decision.canUseNormalSections)
    }
}
