package com.reeler.app.services

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityWindowInfo
import com.reeler.app.core.data.Prefs
import com.reeler.app.core.domain.FeedSample
import com.reeler.app.core.domain.ReelWatchTracker
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.feature_block.BlockReelsOverlayActivity
import com.reeler.app.feature_overlay.ReelCounterOverlay
import com.reeler.app.feature_widget.CounterWidgetProvider
import com.reeler.app.ui.theme.AppTheme

/**
 * Watches the guarded apps' short-video players.
 *
 * - [FeedReader] says which reel is resting on screen; [ReelWatchTracker] decides when it has been
 *   watched. Raw scroll events are never counted.
 * - The floating counter is shown only while a player is on screen.
 * - At the daily limit the player is closed. The reel that used up the budget may be finished;
 *   the next one, or reopening the feed, is what triggers the lock.
 */
class ReelsAccessibilityService : AccessibilityService() {

    private val handler = Handler(Looper.getMainLooper())
    private val reader = FeedReader()
    private val tracker = ReelWatchTracker()
    private var overlay: ReelCounterOverlay? = null
    private var inFeed = false
    private var lastEnforcedAt = 0L
    private var lockedSince: Long? = null
    private var nextLookAt = 0L
    private var lastDecision = ""
    private val isDebuggable by lazy { applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0 }
    private val power by lazy { getSystemService(PowerManager::class.java) }

    private val evaluate = Runnable { evaluateScreen() }

    /** Midnight and clock changes: the widget must not keep showing yesterday. */
    private val dayChange = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            CounterWidgetProvider.refresh(context)
            schedule(0)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        isConnected = true
        if (overlay == null) overlay = ReelCounterOverlay(this)
        registerReceiver(dayChange, IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        })
        CounterWidgetProvider.refresh(this)
        schedule(EVENT_DELAY_MS)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || !Prefs.get(this).mayWatch()) return
        val guarded = TrackedApps.platformOf(event.packageName?.toString()) != null
        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_SCROLLED -> if (guarded) {
                reader.onScrolled(event)
                lookSoon()
            }
            // Content changes constantly while anything plays, so it only earns an unhurried look,
            // and none at all inside a player, where the timer is already looking.
            AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED -> if (guarded && !inFeed) lookSoon(CONTENT_DELAY_MS)
            // Any app's windows can cover or uncover a feed.
            else -> if (guarded || inFeed || event.packageName == null) lookSoon()
        }
    }

    /** Looks shortly, however many events arrive meanwhile. */
    private fun lookSoon(delayMs: Long = EVENT_DELAY_MS) {
        val due = SystemClock.uptimeMillis() + delayMs
        if (handler.hasCallbacks(evaluate) && nextLookAt <= due) return
        schedule(delayMs)
    }

    private fun schedule(delayMs: Long) {
        handler.removeCallbacks(evaluate)
        nextLookAt = SystemClock.uptimeMillis() + delayMs
        handler.postAtTime(evaluate, nextLookAt)
    }

    private fun evaluateScreen() {
        val prefs = Prefs.get(this)
        val sample = if (prefs.mayWatch()) readFeed(prefs) else null
        if (sample == null) {
            leaveFeed()
            return
        }
        inFeed = true
        onFeedSample(prefs, sample)
        // Dwell is measured by looking again. Once the reel is counted, a swipe wakes us instead.
        schedule(if (tracker.isOnCountedReel) IDLE_SAMPLE_MS else SAMPLE_MS)
    }

    /**
     * Looks through every app window rather than only the focused one, so a keyboard, a dialog or a
     * floating video does not hide the feed. A feed shrunk to picture-in-picture is not one.
     */
    private fun readFeed(prefs: Prefs): FeedSample? {
        if (!power.isInteractive) return null
        return windows.asSequence()
            .filter { it.type == AccessibilityWindowInfo.TYPE_APPLICATION && !it.isInPictureInPictureMode }
            .mapNotNull { it.root }
            .mapNotNull(reader::read)
            .firstOrNull { prefs.isAppEnabled(it.app) }
    }

    private fun onFeedSample(prefs: Prefs, sample: FeedSample) {
        val now = SystemClock.elapsedRealtime()
        val wasLocked = prefs.isLocked()
        val watched = tracker.onSample(sample, now, canCount = !wasLocked)
        if (isDebuggable) logDecision(sample, watched)

        if (wasLocked) {
            // The reel that used up the budget may be finished. Anything else closes the feed, once
            // it has had a moment to settle, so a half-swipe on that last reel is forgiven.
            if (tracker.isOnCountedReel) {
                lockedSince = null
            } else {
                val since = lockedSince ?: now.also { lockedSince = it }
                if (now - since >= LOCK_SETTLE_MS) {
                    enforceLock(sample.app, now)
                    return
                }
            }
        } else if (watched) {
            prefs.incrementTodayStrict(sample.app)
            CounterWidgetProvider.refresh(this)
        }
        showOverlay(prefs)
    }

    /** Debug builds only, and never any text from the screen: just where a reel is and the verdict. */
    private fun logDecision(sample: FeedSample, watched: Boolean) {
        val line = "${sample.app} pos=${sample.page?.position} labels=${sample.page?.marks?.size} " +
            "id=${sample.page?.marks?.sum()} ${if (watched) "COUNTED" else if (tracker.isOnCountedReel) "counted" else "waiting"}"
        if (line != lastDecision) Log.i("ReelerFeed", line)
        lastDecision = line
    }

    private fun leaveFeed() {
        overlay?.hide()
        if (!inFeed) return
        inFeed = false
        lockedSince = null
        tracker.onFeedLeft()
    }

    private fun showOverlay(prefs: Prefs) {
        val view = overlay ?: return
        if (!prefs.pillEnabled) {
            view.hide()
            return
        }
        view.show(prefs.todayCount(), prefs.dailyLimit, AppTheme.from(prefs.themeKey), prefs.pillDisplayMode)
    }

    /** One Back closes the player, then the lock screen explains why. Never sends a second Back. */
    private fun enforceLock(app: String, now: Long) {
        overlay?.hide()
        if (now - lastEnforcedAt < ENFORCE_COOLDOWN_MS) return
        lastEnforcedAt = now
        performGlobalAction(GLOBAL_ACTION_BACK)
        handler.postDelayed({
            startActivity(
                Intent(this, BlockReelsOverlayActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    .putExtra(BlockReelsOverlayActivity.EXTRA_PACKAGE_NAME, app),
            )
        }, BLOCK_DELAY_MS)
    }

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        disconnect()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        disconnect()
        super.onDestroy()
    }

    private fun disconnect() {
        handler.removeCallbacksAndMessages(null)
        overlay?.hide()
        if (!isConnected) return
        isConnected = false
        runCatching { unregisterReceiver(dayChange) }
        CounterWidgetProvider.refresh(this)
    }

    companion object {
        /**
         * True only while this process holds a bound service instance. Unlike the secure-settings
         * list, this stays false when Android has disabled a killed service, so the UI can tell
         * "enabled on paper" from "actually counting".
         */
        @Volatile
        var isConnected: Boolean = false
            private set(value) {
                field = value
                onConnectionChanged?.invoke()
            }

        /** Told, on the main thread, when Android starts or stops the service. Set while the app is open. */
        var onConnectionChanged: (() -> Unit)? = null

        /** Whether the user has the service switched on in system settings. */
        fun isEnabled(context: Context): Boolean {
            val expected = ComponentName(context, ReelsAccessibilityService::class.java)
            return Settings.Secure.getString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ).orEmpty().split(':').any { ComponentName.unflattenFromString(it) == expected }
        }

        private const val EVENT_DELAY_MS = 120L
        private const val CONTENT_DELAY_MS = 700L
        private const val SAMPLE_MS = 250L
        private const val IDLE_SAMPLE_MS = 1_000L
        private const val LOCK_SETTLE_MS = 200L
        private const val BLOCK_DELAY_MS = 350L
        private const val ENFORCE_COOLDOWN_MS = 1_500L
    }
}
