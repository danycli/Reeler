package com.reeler.app.core.data

import android.content.Context
import com.reeler.app.core.domain.BonusAllowancePolicy
import com.reeler.app.core.domain.CooldownPolicy
import com.reeler.app.core.domain.DailyLimitPolicy
import java.time.LocalDate

/**
 * Local state for the rebuilt app.
 *
 * The original keeps this in Room and syncs it as `BlockReelsState`
 * (`reels_allowed_count`, `cooldown_time_in_millis`, `block_start_reel_count`, ...).
 * The rebuild keeps the same fields on-device only.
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

    var dailyLimit: Int
        get() = sp.getInt(KEY_DAILY_LIMIT, DEFAULT_DAILY_LIMIT)
        set(value) {
            sp.edit().putInt(KEY_DAILY_LIMIT, value.coerceIn(MIN_LIMIT, MAX_LIMIT)).apply()
        }

    var blockingEnabled: Boolean
        get() = sp.getBoolean(KEY_BLOCKING_ENABLED, true)
        set(value) {
            sp.edit().putBoolean(KEY_BLOCKING_ENABLED, value).apply()
        }

    /** True while the accessibility service is connected. */
    var countingEnabled: Boolean
        get() = sp.getBoolean(KEY_COUNTING_ENABLED, false)
        set(value) {
            sp.edit().putBoolean(KEY_COUNTING_ENABLED, value).apply()
        }

    var cooldownMillis: Long
        get() = sp.getLong(KEY_COOLDOWN_MILLIS, DEFAULT_COOLDOWN_MILLIS)
        set(value) {
            sp.edit().putLong(KEY_COOLDOWN_MILLIS, value.coerceAtLeast(0L)).apply()
        }

    var unlockedUntil: Long
        get() = sp.getLong(KEY_UNLOCKED_UNTIL, 0L)
        set(value) {
            sp.edit().putLong(KEY_UNLOCKED_UNTIL, value).apply()
        }

    fun isUnlocked(now: Long = System.currentTimeMillis()): Boolean =
        CooldownPolicy.isUnlocked(now, unlockedUntil)

    fun unlockFor(millis: Long) {
        unlockedUntil = CooldownPolicy.unlockUntil(System.currentTimeMillis(), millis)
    }

    fun lockNow() {
        unlockedUntil = 0L
    }

    fun countFor(epochDay: Long): Int = sp.getInt(KEY_COUNT + epochDay, 0)

    fun todayCount(): Int = countFor(today())

    fun setTodayCount(count: Int) {
        sp.edit().putInt(KEY_COUNT + today(), count.coerceAtLeast(0)).apply()
    }

    fun incrementToday(): Int {
        val next = todayCount() + 1
        setTodayCount(next)
        return next
    }

    /** Extra reels granted from the block overlay ("Scroll More"). */
    fun bonusAllowance(): Int = BonusAllowancePolicy.allowanceForDay(
        storedAllowance = sp.getInt(KEY_BONUS, 0),
        storedEpochDay = sp.getLong(KEY_BONUS_DAY, 0L),
        currentEpochDay = today(),
    )

    fun addBonus(count: Int) {
        val bonusDay = today()
        val nextAllowance = BonusAllowancePolicy.addAllowance(bonusAllowance(), count)
        sp.edit()
            .putLong(KEY_BONUS_DAY, bonusDay)
            .putInt(KEY_BONUS, nextAllowance)
            .apply()
    }

    fun effectiveLimit(): Int = BonusAllowancePolicy.effectiveLimit(dailyLimit, bonusAllowance())

    fun isLocked(now: Long = System.currentTimeMillis()): Boolean =
        DailyLimitPolicy.shouldBlock(
            count = todayCount(),
            effectiveLimit = effectiveLimit(),
            enforcementEnabled = blockingEnabled && !isUnlocked(now),
        )

    fun isAppEnabled(pkg: String): Boolean = sp.getBoolean(KEY_APP + pkg, true)

    fun setAppEnabled(pkg: String, enabled: Boolean) {
        sp.edit().putBoolean(KEY_APP + pkg, enabled).apply()
    }

    fun history(days: Int): List<Pair<LocalDate, Int>> {
        val today = LocalDate.now()
        return (0 until days).map { offset ->
            val day = today.minusDays(offset.toLong())
            day to countFor(day.toEpochDay())
        }
    }

    companion object {
        const val MIN_LIMIT = 1
        const val MAX_LIMIT = 200
        const val DEFAULT_DAILY_LIMIT = 30
        const val DEFAULT_COOLDOWN_MILLIS = 15 * 60 * 1000L
        const val SCROLL_MORE_REELS = 5

        private const val FILE_NAME = "reeler_prefs"
        private const val KEY_THEME = "theme"
        private const val KEY_DAILY_LIMIT = "daily_limit"
        private const val KEY_BLOCKING_ENABLED = "blocking_enabled"
        private const val KEY_COUNTING_ENABLED = "counting_enabled"
        private const val KEY_COOLDOWN_MILLIS = "cooldown_millis"
        private const val KEY_UNLOCKED_UNTIL = "unlocked_until"
        private const val KEY_COUNT = "count_"
        private const val KEY_BONUS = "bonus_allowance"
        private const val KEY_BONUS_DAY = "bonus_day"
        private const val KEY_APP = "app_"

        @Volatile
        private var instance: Prefs? = null

        fun get(context: Context): Prefs =
            instance ?: synchronized(this) {
                instance ?: Prefs(context).also { instance = it }
            }

        fun today(): Long = LocalDate.now().toEpochDay()
    }
}
