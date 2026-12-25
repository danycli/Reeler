package com.reeler.app.core.domain

/** Vertical extent of a tappable control near the right edge of a page, in pixels. */
data class EdgeButton(val top: Int, val bottom: Int)

/**
 * The column of like, comment and share buttons down the right edge of every short-video player.
 *
 * Ordinary feeds also have right-hand icons, but scattered: one in the header, one beside a post,
 * one under it. Only an unbroken stack counts as a rail.
 */
object ActionRail {
    private const val MIN_BUTTONS = 4
    private const val MAX_GAP = 0.03f

    fun isPresent(buttons: List<EdgeButton>, screenHeight: Int): Boolean {
        var stacked = 0
        var stackBottom = 0
        var stackTop = 0
        for (button in buttons.distinct().sortedBy { it.top }) {
            when {
                // Nested or overlapping with the previous button: the same place in the column.
                stacked > 0 && button.top == stackTop -> stackBottom = maxOf(stackBottom, button.bottom)
                stacked > 0 && button.top - stackBottom <= screenHeight * MAX_GAP -> {
                    stacked++
                    stackTop = button.top
                    stackBottom = maxOf(stackBottom, button.bottom)
                }
                else -> {
                    stacked = 1
                    stackTop = button.top
                    stackBottom = button.bottom
                }
            }
            if (stacked >= MIN_BUTTONS) return true
        }
        return false
    }
}
