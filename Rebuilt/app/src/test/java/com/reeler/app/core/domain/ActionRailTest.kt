package com.reeler.app.core.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Coordinates captured from the real apps on a 1080x2460 screen. */
class ActionRailTest {

    @Test
    fun facebookReelsHasARail() = assertTrue(
        rail(1446 to 1566, 1558 to 1627, 1627 to 1810, 1741 to 1810, 1810 to 1993, 1993 to 2176, 2176 to 2257),
    )

    @Test
    fun instagramHomeFeedIconsAreNotARail() = assertFalse(
        rail(120 to 264, 680 to 790, 2060 to 2180),
    )

    @Test
    fun scatteredPostMenusAreNotARail() = assertFalse(
        rail(282 to 390, 1076 to 1201, 1500 to 1600, 2100 to 2200, 2292 to 2460),
    )

    @Test
    fun oneButtonWithNestedTargetsIsNotARail() = assertFalse(
        rail(1400 to 1500, 1400 to 1490, 1400 to 1480, 1400 to 1470),
    )

    @Test
    fun nothingIsNotARail() = assertFalse(rail())

    private fun rail(vararg spans: Pair<Int, Int>) =
        ActionRail.isPresent(spans.map { EdgeButton(it.first, it.second) }, screenHeight = 2460)
}
