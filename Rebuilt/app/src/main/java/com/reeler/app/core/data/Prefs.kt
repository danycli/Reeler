package com.reeler.app.core.data

import android.content.Context
import android.content.SharedPreferences
import com.reeler.app.core.domain.ConsentPolicy
import com.reeler.app.core.domain.DailyLimitPolicy
import com.reeler.app.core.domain.TrackedApps
import com.reeler.app.core.domain.WeeklyStatisticsPolicy
import java.time.LocalDate

/** Floating-counter display format. */
enum class PillDisplayMode { FRACTION, REMAINING }

/**
 * Local, on-device state for Reeler.
 *
 * Strict mode: there is no bonus allowance, cooldown/unlock timestamp, blocking toggle, or
 * manual reset. The daily count stops at the configured limit and only resets on a new local day.
 */
class Prefs private constructor(context: Context) {

    private val sp = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    /** Selected palette key (see [com.reeler.app.ui.theme.AppTheme]). */
    var themeKey: String
        get() = sp.getString(KEY_THEME, "purple") ?: "purple"
        set(value) {
            sp.edit().putString(KEY_THEME, value).apply()
        }

    /** Strict daily limit, clamped to the 1–120 UI range. */
    var dailyLimit: Int
        get() = sp.getInt(KEY_DAILY_LIMIT, DEFAULT_DAILY_LIMIT)
        set(value) {
            sp.edit()
                .putInt(KEY_DAILY_LIMIT, value.coerceIn(MIN_LIMIT, DailyLimitPolicy.STRICT_MAX_LIMIT))
                .apply()
        }

    /** Prior daily reel habit used as the baseline for "time saved" metrics. */
    var estimatedDailyReels: Int
        get() = sp.getInt(KEY_ESTIMATED_DAILY, DEFAULT_ESTIMATED_DAILY)
        set(value) {
            sp.edit().putInt(KEY_ESTIMATED_DAILY, value.coerceIn(MIN_BASELINE, MAX_BASELINE)).apply()
        }

    /** Onboarding focus-problem ids selected by the user. */
    var problems: Set<String>
        get() = sp.getStringSet(KEY_PROBLEMS, emptySet())?.toSet() ?: emptySet()
        set(value) {
            sp.edit().putStringSet(KEY_PROBLEMS, value).apply()
        }

    /** True once the first-run onboarding flow has been completed. */
    /** The answer given on the accessibility consent screen, or null if it was never shown. */
    var accessibilityConsent: Boolean?
        get() = if (sp.contains(KEY_CONSENT)) sp.getBoolean(KEY_CONSENT, false) else null
        set(value) {
            sp.edit().apply { if (value == null) remove(KEY_CONSENT) else putBoolean(KEY_CONSENT, value) }.apply()
        }

    /** False until the person agrees; the service then ignores everything it is sent. */
    fun mayWatch(): Boolean = ConsentPolicy.mayWatch(accessibilityConsent, onboarded)

    var onboarded: Boolean
        get() = sp.getBoolean(KEY_ONBOARDED, false)
        set(value) {
            sp.edit().putBoolean(KEY_ONBOARDED, value).apply()
        }

    /** Whether the floating counter is shown over short-video feeds. */
    var pillEnabled: Boolean
        get() = sp.getBoolean(KEY_PILL_ENABLED, true)
        set(value) {
            sp.edit().putBoolean(KEY_PILL_ENABLED, value).apply()
        }

    var pillDisplayMode: PillDisplayMode
        get() = if (sp.getString(KEY_PILL_MODE, MODE_FRACTION) == MODE_REMAINING) {
            PillDisplayMode.REMAINING
        } else {
            PillDisplayMode.FRACTION
        }
        set(value) {
            sp.edit().putString(
                KEY_PILL_MODE,
                if (value == PillDisplayMode.REMAINING) MODE_REMAINING else MODE_FRACTION,
            ).apply()
        }

    var celebrationEnabled: Boolean
        get() = sp.getBoolean(KEY_CELEBRATION_ENABLED, true)
        set(value) {
            sp.edit().putBoolean(KEY_CELEBRATION_ENABLED, value).apply()
        }

    /** Whether the app may check GitHub releases for updates in the background. */
    var autoCheckUpdates: Boolean
        get() = sp.getBoolean(KEY_AUTO_CHECK_UPDATES, true)
        set(value) {
            sp.edit().putBoolean(KEY_AUTO_CHECK_UPDATES, value).apply()
        }

    /** Epoch millis of the last update check, used to throttle the 6-hour background interval. */
    var lastUpdateCheckMs: Long
        get() = sp.getLong(KEY_LAST_UPDATE_CHECK, 0L)
        set(value) {
            sp.edit().putLong(KEY_LAST_UPDATE_CHECK, value).apply()
        }

    /** Version the user tapped "Later" on, so the same update is not offered twice. */
    var lastDismissedUpdateVersion: String
        get() = sp.getString(KEY_DISMISSED_UPDATE, "") ?: ""
        set(value) {
            sp.edit().putString(KEY_DISMISSED_UPDATE, value).apply()
        }

    /** Epoch day of the last 7-day streak celebration so it fires at most once per day. */
    var lastCelebratedEpochDay: Long
        get() = sp.getLong(KEY_LAST_CELEBRATED, 0L)
        set(value) {
            sp.edit().putLong(KEY_LAST_CELEBRATED, value).apply()
        }

    fun countFor(epochDay: Long): Int = sp.getInt(KEY_COUNT + epochDay, 0)

    fun todayCount(): Int = countFor(today())

    /** Today's count for one platform. */
    fun todayCountFor(app: String): Int = sp.getInt(appCountKey(today(), app), 0)

    /** The limit in force on [epochDay], recorded when that day's first reel was counted. */
    fun limitFor(epochDay: Long): Int? =
        sp.getInt(KEY_DAY_LIMIT + epochDay, 0).takeIf { it > 0 }

    /**
     * Counts one watched reel in [app]. Stops once today's count reaches the limit. The total, the
     * platform's share and the day's limit are written in one commit, so they cannot disagree.
     */
    fun incrementTodayStrict(app: String): Int {
        val day = today()
        val current = countFor(day)
        if (DailyLimitPolicy.shouldBlock(current, dailyLimit)) return current
        val next = current + 1
        sp.edit()
            .putInt(KEY_COUNT + day, next)
            .putInt(appCountKey(day, app), sp.getInt(appCountKey(day, app), 0) + 1)
            .putInt(KEY_DAY_LIMIT + day, dailyLimit)
            .apply()
        return next
    }

    private fun appCountKey(day: Long, app: String) = "$KEY_COUNT${day}_$app"

    /** Initial limit set during onboarding, before strict enforcement begins. */
    fun setInitialLimit(limit: Int) {
        dailyLimit = limit.coerceIn(MIN_LIMIT, DailyLimitPolicy.STRICT_MAX_LIMIT)
    }

    /** Strict limit update: rejects raising the limit once today's count already reached it. */
    fun setDailyLimitStrict(nextLimit: Int): Boolean {
        val clamped = nextLimit.coerceIn(MIN_LIMIT, DailyLimitPolicy.STRICT_MAX_LIMIT)
        if (!DailyLimitPolicy.canUpdateDailyLimit(dailyLimit, clamped, todayCount())) return false
        dailyLimit = clamped
        sp.edit().putInt(KEY_DAY_LIMIT + today(), clamped).apply()
        return true
    }

    /** Strict lock state: count at/above the limit. No cooldown or toggle can bypass it. */
    fun isLocked(): Boolean = DailyLimitPolicy.shouldBlock(todayCount(), dailyLimit)

    fun isAppEnabled(pkg: String): Boolean = sp.getBoolean(KEY_APP + pkg, true)

    /**
     * Strict toggle: a platform cannot be switched off while the day is locked, which would
     * otherwise reopen its feed, and the last guarded platform always stays on.
     */
    fun setAppEnabledStrict(pkg: String, enabled: Boolean): Boolean {
        if (!enabled && (isLocked() || enabledAppCount() <= 1)) return false
        setAppEnabled(pkg, enabled)
        return true
    }

    fun setAppEnabled(pkg: String, enabled: Boolean) {
        sp.edit().putBoolean(KEY_APP + pkg, enabled).apply()
    }

    /** Number of tracked apps currently enabled (used to keep at least one guarded). */
    fun enabledAppCount(): Int = TrackedApps.all.count { isAppEnabled(it) }

    /**
     * Local date the app started tracking. Days before it are not part of the user's history, so
     * a fresh install shows only today instead of six fabricated zero-count days.
     */
    fun trackedSince(): LocalDate {
        val stored = sp.getLong(KEY_TRACKED_SINCE, 0L)
        if (stored > 0L) return LocalDate.ofEpochDay(stored)
        val today = today()
        // Keep any history recorded before this key existed instead of collapsing it to today.
        val earliestCounted = (0L until WeeklyStatisticsPolicy.DAYS_IN_WEEK)
            .map { today - it }
            .lastOrNull { countFor(it) > 0 }
        val start = earliestCounted ?: today
        sp.edit().putLong(KEY_TRACKED_SINCE, start).apply()
        return LocalDate.ofEpochDay(start)
    }

    fun history(days: Int): List<Pair<LocalDate, Int>> {
        val today = LocalDate.now()
        return (0 until days).map { offset ->
            val day = today.minusDays(offset.toLong())
            day to countFor(day.toEpochDay())
        }
    }

    fun addListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) =
        sp.registerOnSharedPreferenceChangeListener(listener)

    fun removeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) =
        sp.unregisterOnSharedPreferenceChangeListener(listener)

    companion object {
        const val MIN_LIMIT = 1
        const val DEFAULT_DAILY_LIMIT = 30
        const val MIN_BASELINE = 5
        const val MAX_BASELINE = 200
        const val DEFAULT_ESTIMATED_DAILY = 50

        private const val FILE_NAME = "reeler_prefs"
        private const val KEY_THEME = "theme"
        private const val KEY_DAILY_LIMIT = "daily_limit"
        private const val KEY_ESTIMATED_DAILY = "estimated_daily"
        private const val KEY_PROBLEMS = "problems"
        private const val KEY_CONSENT = "accessibility_consent"
        private const val KEY_ONBOARDED = "onboarded_v2"
        private const val KEY_PILL_ENABLED = "pill_enabled"
        private const val KEY_PILL_MODE = "pill_display_mode"
        private const val KEY_CELEBRATION_ENABLED = "celebration_enabled"
        private const val KEY_LAST_CELEBRATED = "last_celebrated_day"
        private const val KEY_AUTO_CHECK_UPDATES = "auto_check_updates"
        private const val KEY_LAST_UPDATE_CHECK = "last_update_check_ms"
        private const val KEY_DISMISSED_UPDATE = "dismissed_update_version"
        private const val KEY_TRACKED_SINCE = "tracked_since"
        private const val KEY_COUNT = "count_"
        private const val KEY_DAY_LIMIT = "limit_"
        private const val KEY_APP = "app_"

        private const val MODE_FRACTION = "fraction"
        private const val MODE_REMAINING = "remaining"

        @Volatile
        private var instance: Prefs? = null

        fun get(context: Context): Prefs =
            instance ?: synchronized(this) {
                instance ?: Prefs(context).also { instance = it }
            }

        fun today(): Long = LocalDate.now().toEpochDay()
    }
}
