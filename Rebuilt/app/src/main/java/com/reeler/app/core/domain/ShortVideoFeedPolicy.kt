package com.reeler.app.core.domain

import java.util.Locale

data class SectionLabel(
    val value: String,
    val isSelected: Boolean = false,
    val isChecked: Boolean = false,
)

/** Conservative section and direction checks for the currently supported short-video surfaces. */
object ShortVideoFeedPolicy {

    private val sectionMarkers = mapOf(
        TrackedApps.INSTAGRAM to listOf("reels"),
        TrackedApps.FACEBOOK to listOf("reels"),
        TrackedApps.YOUTUBE to listOf("shorts"),
        TrackedApps.SNAPCHAT to listOf("spotlight"),
    )

    /** Unknown apps, unselected/missing labels, and labels for another section fail closed. */
    fun isShortVideoSection(packageName: String?, labels: Iterable<SectionLabel>): Boolean {
        val markers = sectionMarkers[packageName] ?: return false
        return labels.any { label ->
            (label.isSelected || label.isChecked) && markers.any { marker ->
                containsWord(label.value.lowercase(Locale.ROOT), marker)
            }
        }
    }

    fun shouldCountForwardScroll(
        packageName: String?,
        labels: Iterable<SectionLabel>,
        scrollDeltaX: Int,
        scrollDeltaY: Int,
    ): Boolean = scrollDeltaY > 0 &&
        scrollDeltaY.toLong() >= kotlin.math.abs(scrollDeltaX.toLong()) &&
        isShortVideoSection(packageName, labels)

    private fun containsWord(text: String, word: String): Boolean {
        var start = text.indexOf(word)
        while (start >= 0) {
            val end = start + word.length
            val leftBoundary = start == 0 || !text[start - 1].isLetterOrDigit()
            val rightBoundary = end == text.length || !text[end].isLetterOrDigit()
            if (leftBoundary && rightBoundary) return true
            start = text.indexOf(word, start + word.length)
        }
        return false
    }
}
