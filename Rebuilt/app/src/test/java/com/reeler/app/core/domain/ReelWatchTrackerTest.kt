package com.reeler.app.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReelWatchTrackerTest {

    private val tracker = ReelWatchTracker()
    private var now = 0L
    private var count = 0

    @Test
    fun theFirstReelCountsWithoutAnySwipe() {
        watch("a")
        assertEquals(1, count)
    }

    @Test
    fun eachNewReelCountsExactlyOnceHoweverLongItLoops() {
        watch("a", ms = 60_000)
        watch("b")
        watch("c")
        assertEquals(3, count)
    }

    @Test
    fun halfSwipeThatSpringsBackDoesNotCountAgain() {
        watch("a")
        repeat(5) { swiping(); watch("a") }
        assertEquals(1, count)
    }

    @Test
    fun goingBackAndForthBetweenWatchedReelsIsFree() {
        watch("a", position = 0)
        watch("b", position = 1)
        repeat(4) {
            watch("a", position = 0)
            watch("b", position = 1)
        }
        assertEquals(2, count)
    }

    @Test
    fun reelsFlickedPastWithoutStoppingAreNotWatched() {
        watch("a")
        listOf("b", "c", "d").forEach { watch(it, ms = 500); swiping() }
        watch("e")
        assertEquals(2, count)
    }

    @Test
    fun dwellDoesNotAccumulateAcrossInterruptedLooks() {
        repeat(4) { watch("a", ms = 700); swiping() }
        assertEquals(0, count)
    }

    @Test
    fun leavingAndReopeningOnTheSameReelDoesNotCountItAgain() {
        watch("a", position = 4)
        tracker.onFeedLeft()
        watch("a", position = 4)
        assertEquals(1, count)
    }

    @Test
    fun aRebuiltFeedCountsItsNewReelsEvenAtTheSamePositions() {
        for (i in 0..3) watch("first$i", position = i)
        tracker.onFeedLeft()
        for (i in 0..3) watch("second$i", position = i)
        assertEquals(8, count)
    }

    @Test
    fun theSameLabelsInTwoAppsAreTwoReels() {
        watch("a", app = TrackedApps.YOUTUBE)
        watch("a", app = TrackedApps.INSTAGRAM)
        assertEquals(2, count)
    }

    @Test
    fun aTickingLikeCounterIsStillTheSameReel() {
        watch("a")
        swiping()
        watch(marksOf("a") - "a-likes".hashCode() + "a-likes-later".hashCode())
        assertEquals(1, count)
    }

    @Test
    fun aReelWhoseCaptionLoadsLateIsCountedOnceItIsRecognisable() {
        watch("a")
        swiping()
        watch(COMMON)
        assertEquals(1, count)
        watch("b")
        assertEquals(2, count)
    }

    @Test
    fun reelsWithoutLabelsFallBackToTheirPosition() {
        watch(emptySet(), position = 0)
        watch(emptySet(), position = 1)
        watch(emptySet(), position = 0)
        assertEquals(2, count)
    }

    @Test
    fun theCountedReelStaysCurrentThroughAHalfSwipeButNotOnTheNextReel() {
        watch("a")
        swiping()
        assertTrue(tracker.isOnCountedReel)
        watch("a", ms = 250)
        assertTrue(tracker.isOnCountedReel)
        watch("b", ms = 250)
        assertFalse(tracker.isOnCountedReel)
        watch("b")
        tracker.onFeedLeft()
        assertFalse(tracker.isOnCountedReel)
    }

    @Test
    fun onceLockedANewReelNeverBecomesTheCountedOneHoweverLongItPlays() {
        watch("last")
        repeat(40) {
            val counted = tracker.onSample(FeedSample("app", ReelPage(marksOf("next"))), now, canCount = false)
            assertFalse(counted)
            assertFalse(tracker.isOnCountedReel)
            now += STEP
        }
    }

    private fun watch(name: String, position: Int? = null, ms: Long = 1_500, app: String = "app") =
        watch(marksOf(name), position, ms, app)

    private fun watch(marks: Set<Int>, position: Int? = null, ms: Long = 1_500, app: String = "app") {
        val end = now + ms
        while (now <= end) {
            if (tracker.onSample(FeedSample(app, ReelPage(marks, position)), now)) count++
            now += STEP
        }
    }

    /** Shaped like the real thing: some labels every reel has, more that only this one has. */
    private fun marksOf(name: String): Set<Int> =
        COMMON + listOf("author", "caption", "audio", "likes", "comments", "shares", "saves").map { "$name-$it".hashCode() }

    private fun swiping() {
        tracker.onSample(FeedSample("app", null), now)
        now += STEP
    }

    private companion object {
        const val STEP = 250L
        val COMMON = listOf("Like", "Comment", "Share", "Save", "Follow").map(String::hashCode).toSet()
    }
}
