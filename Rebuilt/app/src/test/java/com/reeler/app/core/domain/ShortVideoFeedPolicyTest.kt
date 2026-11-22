package com.reeler.app.core.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShortVideoFeedPolicyTest {

    @Test
    fun eachTrackedAppRequiresItsOwnSelectedSectionLabel() {
        assertTrue(ShortVideoFeedPolicy.isShortVideoSection(TrackedApps.INSTAGRAM, listOf(selected("Reels"))))
        assertTrue(ShortVideoFeedPolicy.isShortVideoSection(TrackedApps.FACEBOOK, listOf(selected("Reels tab"))))
        assertTrue(ShortVideoFeedPolicy.isShortVideoSection(TrackedApps.YOUTUBE, listOf(selected("Shorts"))))
        assertTrue(ShortVideoFeedPolicy.isShortVideoSection(TrackedApps.SNAPCHAT, listOf(checked("Spotlight"))))
    }

    @Test
    fun missingOrUnrelatedSelectedSection_failsClosed() {
        assertFalse(ShortVideoFeedPolicy.isShortVideoSection(TrackedApps.YOUTUBE, emptyList()))
        assertFalse(ShortVideoFeedPolicy.isShortVideoSection(TrackedApps.YOUTUBE, listOf(selected("Home"))))
        assertFalse(ShortVideoFeedPolicy.isShortVideoSection(TrackedApps.YOUTUBE, listOf(SectionLabel("Shorts"))))
        assertFalse(ShortVideoFeedPolicy.isShortVideoSection("com.example.other", listOf(selected("Shorts"))))
    }

    @Test
    fun sectionMarkerMustBeAWholeWord() {
        assertFalse(ShortVideoFeedPolicy.isShortVideoSection(TrackedApps.YOUTUBE, listOf(selected("Shortsighted"))))
        assertTrue(ShortVideoFeedPolicy.isShortVideoSection(TrackedApps.YOUTUBE, listOf(selected("YouTube Shorts"))))
        assertTrue(ShortVideoFeedPolicy.isShortVideoSection(TrackedApps.YOUTUBE, listOf(selected("Shortsighted then YouTube Shorts"))))
    }

    @Test
    fun onlyPositiveVerticalScrollInShortVideoSectionCounts() {
        val labels = listOf(selected("Shorts"))

        assertTrue(ShortVideoFeedPolicy.shouldCountForwardScroll(TrackedApps.YOUTUBE, labels, 0, 1))
        assertFalse(ShortVideoFeedPolicy.shouldCountForwardScroll(TrackedApps.YOUTUBE, labels, 1, 0))
        assertFalse(ShortVideoFeedPolicy.shouldCountForwardScroll(TrackedApps.YOUTUBE, labels, 0, -1))
        assertFalse(ShortVideoFeedPolicy.shouldCountForwardScroll(TrackedApps.YOUTUBE, listOf(selected("Home")), 0, 1))
    }

    private fun selected(value: String) = SectionLabel(value, isSelected = true)

    private fun checked(value: String) = SectionLabel(value, isChecked = true)
}
