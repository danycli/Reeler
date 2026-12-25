package com.reeler.app.services

import android.graphics.Rect
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.reeler.app.core.domain.ActionRail
import com.reeler.app.core.domain.EdgeButton
import com.reeler.app.core.domain.FeedSample
import com.reeler.app.core.domain.ReelPage
import com.reeler.app.core.domain.TrackedApps
import kotlin.math.abs

/**
 * Finds the short-video player in a window and says which reel is resting in it.
 *
 * Detection keys on the player itself, not on a selected tab, so a reel opened from the home feed,
 * a profile, search or a message is recognised exactly like one in the Reels tab, whatever the
 * phone's language. YouTube and Instagram name their player. Facebook strips its names, so there
 * (and as a fallback everywhere) the player is recognised by shape: one page filling a scrolling
 * list, with a column of action buttons down its right edge.
 */
class FeedReader {

    /** Settled position from the last scroll event, for players that show it nowhere else. */
    private var scrolledTo: Int? = null

    fun onScrolled(event: AccessibilityEvent) {
        scrolledTo = event.fromIndex.takeIf { it >= 0 && it == event.toIndex }
    }

    /** Null when no short-video player is on screen. */
    fun read(root: AccessibilityNodeInfo): FeedSample? {
        val pkg = root.packageName?.toString()
        val app = TrackedApps.platformOf(pkg) ?: return null
        findNamedPlayer(app, pkg.orEmpty(), root)?.let { player ->
            return FeedSample(app, restingPage(player)?.let(::describe))
        }
        return findPlayerByShape(root)?.let { FeedSample(app, describe(it)) }
    }

    private fun findNamedPlayer(app: String, pkg: String, root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val id = PLAYER_IDS[app] ?: return null
        return root.findAccessibilityNodeInfosByViewId("$pkg:id/$id").firstOrNull { it.isVisibleToUser }
    }

    /** The page filling the player, aligned with its top; null mid-swipe. */
    private fun restingPage(player: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val frame = player.bounds()
        if (frame.height() <= 0) return null
        for (index in 0 until player.childCount) {
            val child = player.getChild(index) ?: continue
            if (!child.isVisibleToUser) continue
            val bounds = child.bounds()
            val slack = frame.height() * EDGE_SLACK
            if (abs(bounds.top - frame.top) > slack || abs(bounds.bottom - frame.bottom) > slack) continue
            // A ViewPager2 wraps its pages in a list of the same size.
            return if (child.isScrollable && child.childCount > 0) restingPage(child) else child
        }
        return null
    }

    private fun findPlayerByShape(root: AccessibilityNodeInfo): AccessibilityNodeInfo? {
        val screen = root.bounds()
        if (screen.height() <= 0) return null
        val queue = ArrayDeque(listOf(root))
        var looked = 0
        while (queue.isNotEmpty() && looked++ < MAX_NODES) {
            val node = queue.removeFirst()
            if (node.isScrollable) {
                restingPage(node)?.takeIf { it.hasActionRail(screen) }?.let { return it }
            }
            for (index in 0 until node.childCount) {
                val child = node.getChild(index) ?: continue
                // Anything too small to hold a full-screen player is skipped with all it contains.
                if (child.isVisibleToUser && child.bounds().height() >= screen.height() * MIN_PLAYER_SHARE) {
                    queue.addLast(child)
                }
            }
        }
        return null
    }

    private fun AccessibilityNodeInfo.hasActionRail(screen: Rect): Boolean {
        val left = screen.left + screen.width() * RAIL_START
        val buttons = ArrayList<EdgeButton>()
        forEachVisible { node ->
            if (node.isClickable) {
                val bounds = node.bounds()
                if (bounds.left >= left && bounds.height() < screen.height() * MAX_RAIL_BUTTON) {
                    buttons += EdgeButton(bounds.top, bounds.bottom)
                }
            }
        }
        return ActionRail.isPresent(buttons, screen.height())
    }

    private fun describe(page: AccessibilityNodeInfo): ReelPage {
        val marks = HashSet<Int>()
        page.forEachVisible { node ->
            node.text?.takeIf(CharSequence::isNotBlank)?.let { marks += it.toString().hashCode() }
            node.contentDescription?.takeIf(CharSequence::isNotBlank)?.let { marks += it.toString().hashCode() }
        }
        val row = page.collectionItemInfo?.rowIndex?.takeIf { it >= 0 }
        return ReelPage(marks, row ?: scrolledTo)
    }

    private inline fun AccessibilityNodeInfo.forEachVisible(action: (AccessibilityNodeInfo) -> Unit) {
        val stack = ArrayDeque(listOf(this))
        var looked = 0
        while (stack.isNotEmpty() && looked++ < MAX_NODES) {
            val node = stack.removeLast()
            action(node)
            for (index in 0 until node.childCount) {
                node.getChild(index)?.takeIf { it.isVisibleToUser }?.let(stack::addLast)
            }
        }
    }

    private fun AccessibilityNodeInfo.bounds() = Rect().also(::getBoundsInScreen)

    private companion object {
        val PLAYER_IDS = mapOf(
            TrackedApps.YOUTUBE to "reel_recycler",
            TrackedApps.INSTAGRAM to "clips_viewer_view_pager",
        )
        const val EDGE_SLACK = 0.02f
        const val MIN_PLAYER_SHARE = 0.6f
        const val RAIL_START = 0.78f
        const val MAX_RAIL_BUTTON = 0.15f
        const val MAX_NODES = 250
    }
}
