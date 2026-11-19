package com.reeler.app.services

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import com.reeler.app.core.data.Prefs
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.feature_block.BlockReelsOverlayActivity
import com.reeler.app.feature_overlay.ReelCounterOverlay
import com.reeler.app.feature_widget.CounterWidgetProvider
import com.reeler.app.ui.theme.AppTheme

/**
 * Ported from the original app's ReelsAccessibilityService.
 *
 * Counts forward scrolls inside the tracked apps, locks reels once today's count reaches the
 * daily limit, and keeps the floating counter pill in sync with the foreground app.
 */
class ReelsAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private var lastCountedAt = 0L
    private var blockScheduled = false
    private var overlay: ReelCounterOverlay? = null

    private val visibilityCheck = Runnable { syncOverlay() }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Prefs.get(this).countingEnabled = true
        CounterWidgetProvider.refresh(this)
        if (overlay == null) overlay = ReelCounterOverlay(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return
        val pkg = event.packageName?.toString()

        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> if (pkg != null) onScrolled(pkg, event)
            AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED,
            AccessibilityEvent.TYPE_WINDOWS_CHANGED,
            -> {
                // The active window is only reliable a moment after the event.
                handler.removeCallbacks(visibilityCheck)
                handler.postDelayed(visibilityCheck, 250)

                val prefs = Prefs.get(this)
                if (pkg != null && TrackedApps.contains(pkg) && prefs.isLocked() &&
                    prefs.countingEnabled && prefs.isAppEnabled(pkg)
                ) {
                    scheduleBlock(pkg)
                }
            }
        }
    }

    private fun syncOverlay() {
        val overlayView = overlay ?: ReelCounterOverlay(this).also { overlay = it }
        val prefs = Prefs.get(this)
        val pkg = activeTrackedPackage()

        if (pkg == null || !prefs.countingEnabled || !prefs.isAppEnabled(pkg)) {
            overlayView.hide()
            return
        }
        overlayView.show(prefs.todayCount(), prefs.effectiveLimit(), AppTheme.from(prefs.themeKey).accent)
    }

    /** Package of the app currently on screen, but only if Reeler tracks it. */
    private fun activeTrackedPackage(): String? {
        val root = rootInActiveWindow ?: return null
        val pkg = root.packageName?.toString() ?: return null
        return pkg.takeIf { TrackedApps.contains(it) }
    }

    private fun onScrolled(pkg: String, event: AccessibilityEvent) {
        if (!TrackedApps.contains(pkg)) return

        val prefs = Prefs.get(this)
        if (!prefs.countingEnabled || !prefs.isAppEnabled(pkg)) return

        // Positive deltas mean the feed moved forward (a new reel).
        if (event.scrollDeltaY <= 0 && event.scrollDeltaX <= 0) return

        val now = System.currentTimeMillis()
        if (now - lastCountedAt < SCROLL_DEBOUNCE_MS) return
        lastCountedAt = now

        prefs.incrementToday()
        CounterWidgetProvider.refresh(this)
        overlay?.update(
            prefs.todayCount(),
            prefs.effectiveLimit(),
            AppTheme.from(prefs.themeKey).accent,
        )

        if (prefs.isLocked()) {
            performGlobalAction(GLOBAL_ACTION_BACK)
            scheduleBlock(pkg)
        }
    }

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
    }
}
