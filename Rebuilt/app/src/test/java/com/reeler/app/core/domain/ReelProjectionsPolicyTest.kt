package com.reeler.app.core.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ReelProjectionsPolicyTest {

    @Test
    fun `calculate scales daily reels across periods`() {
        val p = ReelProjectionsPolicy.calculate(10)
        assertEquals(10, p.daily)
        assertEquals(70, p.weekly)
        assertEquals(300, p.monthly)
        assertEquals(3650, p.yearly)
    }

    @Test
    fun `calculate clamps negative to zero`() {
        val p = ReelProjectionsPolicy.calculate(-5)
        assertEquals(0, p.daily)
        assertEquals(0, p.weekly)
        assertEquals(0, p.yearly)
    }

    @Test
    fun `formatDurationMinutes formats sub-hour and multi-hour`() {
        assertEquals("45 min", ReelProjectionsPolicy.formatDurationMinutes(45))
        assertEquals("1 hr", ReelProjectionsPolicy.formatDurationMinutes(60))
        assertEquals("2h 30m", ReelProjectionsPolicy.formatDurationMinutes(150))
    }

    @Test
    fun `formatDurationMinutes clamps negative to zero`() {
        assertEquals("0 min", ReelProjectionsPolicy.formatDurationMinutes(-10))
    }
}
