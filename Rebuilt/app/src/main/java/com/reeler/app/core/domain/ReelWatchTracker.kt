package com.reeler.app.core.domain

/**
 * What identifies a reel on screen.
 *
 * @param marks hashes of the labels on the reel (author, caption, counters). They exist only in
 *   memory; the text itself is never kept.
 * @param position place in the feed, when the app reveals it. Used only while [marks] is too thin.
 */
data class ReelPage(val marks: Set<Int>, val position: Int? = null)

/** What a short-video player shows right now; [page] is null while it is between two reels. */
data class FeedSample(val app: String, val page: ReelPage?)

/**
 * Decides when a reel has been watched.
 *
 * A reel counts once, when it has rested on screen for [dwellMs]. Half-swipes that spring back,
 * returning to an earlier reel, a looping reel, comments opened over it and taps all show the same
 * reel, so none of them count again. Reels flicked past without stopping do not count at all.
 */
class ReelWatchTracker(
    private val dwellMs: Long = DWELL_MS,
    private val memory: Int = MEMORY,
) {
    private class Reel(val app: String, var marks: Set<Int>, val position: Int?)

    /** Reels already counted, oldest first. */
    private val counted = ArrayDeque<Reel>()
    private var resting: Reel? = null
    private var restingSince = 0L
    private var current: Reel? = null

    /** True while the reel counted last is still the one being watched, mid-swipe included. */
    val isOnCountedReel: Boolean get() = current != null

    /**
     * Feeds one observation; returns true exactly when another reel has now been watched.
     * With [canCount] false (the day is locked) the feed is only followed: a new reel can never
     * become the counted one, which would otherwise let it play on past the limit.
     */
    fun onSample(sample: FeedSample, now: Long, canCount: Boolean = true): Boolean {
        val page = sample.page ?: run {
            resting = null
            return false
        }

        val reel = resting?.takeIf { it.shows(sample.app, page) } ?: run {
            // Back on the reel that was just counted: carry on as if nothing happened.
            val same = current?.takeIf { it.shows(sample.app, page) }
            current = same
            restingSince = now
            (same ?: Reel(sample.app, page.marks, page.position)).also { resting = it }
        }
        // Labels load in and counters tick while a reel plays, so its identity keeps up.
        if (reel.marks.size < MAX_MARKS) reel.marks = reel.marks + page.marks

        if (!canCount || reel === current || now - restingSince < dwellMs) return false
        // Checked again on every look: a page whose caption has not loaded yet can resemble another.
        if (counted.any { it.shows(sample.app, page) }) return false

        counted.addLast(reel)
        if (counted.size > memory) counted.removeFirst()
        current = reel
        return true
    }

    /** The player is no longer on screen. What was counted is remembered for the way back. */
    fun onFeedLeft() {
        resting = null
        current = null
    }

    private fun Reel.shows(app: String, page: ReelPage): Boolean {
        if (this.app != app) return false
        val smaller = minOf(marks.size, page.marks.size)
        if (smaller < MIN_MARKS) return position == page.position
        return marks.count { it in page.marks } >= smaller * SAME_REEL_OVERLAP
    }

    companion object {
        const val DWELL_MS = 1_000L

        /**
         * Measured on Instagram, YouTube and Facebook: the same reel seen again shares all of its
         * labels, while two different reels share at most 44% (the "Like" and "Share" kind).
         */
        private const val SAME_REEL_OVERLAP = 0.7f
        private const val MIN_MARKS = 4
        private const val MAX_MARKS = 60
        private const val MEMORY = 500
    }
}
