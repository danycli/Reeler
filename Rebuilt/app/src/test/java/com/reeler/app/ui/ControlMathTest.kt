package com.reeler.app.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ControlMathTest {

    @Test
    fun sliderSnapsToStepsAndStaysInRange() {
        assertEquals(29, snapToStep(28.9999f, 1..120, 1))
        assertEquals(75, snapToStep(76.9f, 5..200, 5))
        assertEquals(200, snapToStep(999f, 5..200, 5))
        assertEquals(1, snapToStep(Float.MIN_VALUE, 1..1, 1))
    }

    @Test
    fun tensWheelMovesOnlyWhileTheUnitsWheelWraps() {
        assertEquals(1f, wheelPosition(18f, 1), 0.001f)
        assertEquals(1f, wheelPosition(19f, 1), 0.001f)
        assertEquals(1.5f, wheelPosition(19.5f, 1), 0.001f)
        assertEquals(2f, wheelPosition(20f, 1), 0.001f)
        assertEquals(0f, wheelPosition(99f, 2), 0.001f)
        assertEquals(1f, wheelPosition(100f, 2), 0.001f)
    }
}
