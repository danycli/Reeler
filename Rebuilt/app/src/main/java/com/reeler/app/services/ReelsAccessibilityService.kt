package com.reeler.app.services

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.reeler.app.core.data.Prefs
import com.reeler.app.core.domain.SectionLabel
import com.reeler.app.core.domain.ShortVideoFeedPolicy
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.feature_block.BlockReelsOverlayActivity
import com.reeler.app.feature_overlay.ReelCounterOverlay
import com.reeler.app.feature_widget.CounterWidgetProvider
import com.reeler.app.ui.theme.AppTheme

/**
 * Ported from the original app's ReelsAccessibilityService.
 *
 * Counts forward-dominant vertical scrolls in recognized short-video sections and keeps the
 * floating counter pill scoped to those sections.
 */
class ReelsAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastCountedAt = 0L
    private var blockScheduled = false
    private var overlay: ReelCounterOverlay? = null

    private val visibilityCheck = Runnable {
        syncOverlay()?.let(::enforceLockIfNeeded)
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Prefs.get(this).countingEnabled = true
        CounterWidgetProvider.refresh(this)
        if (overlay == null) overlay = ReelCounterOverlay(this)
        handler.postDelayed(visibilityCheck, 250)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString()

        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> if (pkg != null) onScrolled(pkg, event)
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOWS_CHANGED,
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED,
            -> {
                // The active window is only reliable a moment after the event.
                handler.removeCallbacks(visibilityCheck)
                handler.postDelayed(visibilityCheck, 250)
            }
        }
    }

    /** Synchronizes the pill only while a selected short-video section is exposed. */
    private fun syncOverlay(): String? {
        val overlayView = overlay ?: ReelCounterOverlay(this).also { overlay = it }
        val prefs = Prefs.get(this)
        val pkg = activeShortVideoPackage()

        if (pkg == null || !prefs.countingEnabled || !prefs.isAppEnabled(pkg)) {
            overlayView.hide()
            return null
        }
        overlayView.show(prefs.todayCount(), prefs.effectiveLimit(), AppTheme.from(prefs.themeKey).accent)
        return pkg
    }

    /** Package of the active app when a selected short-video section can be identified. */
    private fun activeShortVideoPackage(): String? {
        val root = rootInActiveWindow ?: return null
        return try {
            val pkg = root.packageName?.toString() ?: return null
            if (!TrackedApps.contains(pkg)) return null
            val selectedLabels = sectionLabels(root)
            pkg.takeIf { ShortVideoFeedPolicy.isShortVideoSection(pkg, selectedLabels) }
        } finally {
            recycleNode(root)
        }
    }

    private fun onScrolled(pkg: String, event: AccessibilityEvent) {
        if (!TrackedApps.contains(pkg)) return

        val prefs = Prefs.get(this)
        if (!prefs.countingEnabled || !prefs.isAppEnabled(pkg)) return

        val root = rootInActiveWindow ?: return
        val inShortVideoSection = try {
            val rootPackage = root.packageName?.toString()
            rootPackage == pkg && ShortVideoFeedPolicy.shouldCountForwardScroll(
                pkg,
                sectionLabels(root),
                event.scrollDeltaX,
                event.scrollDeltaY,
            )
        } finally {
            recycleNode(root)
        }
        if (!inShortVideoSection) {
            syncOverlay()
            return
        }

        val now = System.currentTimeMillis()
        if (now - lastCountedAt < SCROLL_DEBOUNCE_MS) return
        lastCountedAt = now

        prefs.incrementToday()
        CounterWidgetProvider.refresh(this)
        val overlayView = overlay ?: ReelCounterOverlay(this).also { overlay = it }
        overlayView.show(
            prefs.todayCount(),
            prefs.effectiveLimit(),
            AppTheme.from(prefs.themeKey).accent,
        )

        enforceLockIfNeeded(pkg)
    }

    private fun enforceLockIfNeeded(pkg: String) {
        val prefs = Prefs.get(this)
        if (!prefs.countingEnabled || !prefs.isAppEnabled(pkg) || !prefs.isLocked()) return
        performGlobalAction(GLOBAL_ACTION_BACK)
        scheduleBlock(pkg)
    }

    /** Collects labels only from selected/checked nodes; unknown context is intentionally ignored. */
    private fun sectionLabels(root: AccessibilityNodeInfo): List<SectionLabel> {
        val labels = mutableListOf<SectionLabel>()
        val pending = ArrayDeque<AccessibilityNodeInfo>()
        var visited = 0

        fun collectLabel(node: AccessibilityNodeInfo) = node.toSectionLabels().let(labels::addAll)

        collectLabel(root)
        for (index in 0 until root.childCount) {
            if (pending.size >= MAX_CONTEXT_NODES) break
            root.getChild(index)?.let(pending::addLast)
        }

        while (pending.isNotEmpty()) {
            val node = pending.removeFirst()
            if (visited >= MAX_CONTEXT_NODES) {
                recycleNode(node)
                continue
            }
            visited++
            try {
                collectLabel(node)
                for (index in 0 until node.childCount) {
                    if (visited + pending.size >= MAX_CONTEXT_NODES) break
                    node.getChild(index)?.let(pending::addLast)
                }
            } finally {
                recycleNode(node)
            }
        }
        return labels
    }

    @Suppress("DEPRECATION")
    private fun AccessibilityNodeInfo.toSectionLabels(): List<SectionLabel> {
        val selected = isSelected
        val checked = isCheckable && isChecked
        if (!selected && !checked) return emptyList()
        return buildList {
            text?.toString()?.takeIf(String::isNotBlank)?.let {
                add(SectionLabel(it, isSelected = selected, isChecked = checked))
            }
            contentDescription?.toString()?.takeIf(String::isNotBlank)?.let {
                add(SectionLabel(it, isSelected = selected, isChecked = checked))
            }
        }
    }

    @Suppress("DEPRECATION")
    private fun recycleNode(node: AccessibilityNodeInfo) = node.recycle()

    private fun scheduleBlock(pkg: String) {
        if (blockScheduled) return
        blockScheduled = true
        handler.postDelayed({
            blockScheduled = false
            overlay?.hide()
            startActivity(
                Intent(this, BlockReelsOverlayActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra(BlockReelsOverlayActivity.EXTRA_PACKAGE_NAME, pkg)
                }
            )
        }, BLOCK_DELAY_MS)
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        Prefs.get(this).countingEnabled = false
        CounterWidgetProvider.refresh(this)
        overlay?.hide()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        Prefs.get(this).countingEnabled = false
        overlay?.hide()
        super.onDestroy()
    }

    private companion object {
        const val SCROLL_DEBOUNCE_MS = 700L
        const val BLOCK_DELAY_MS = 350L
        const val MAX_CONTEXT_NODES = 500
    }
}
