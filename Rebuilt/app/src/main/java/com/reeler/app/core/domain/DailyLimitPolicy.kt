package com.reeler.app.core.domain

/**
 * Pure, strict daily-count rules shared by [com.reeler.app.core.data.Prefs] and JVM tests.
 *
 * There is intentionally no bonus allowance, cooldown, or enforcement toggle: once the count
 * reaches the configured limit, short-video access is blocked until the next local day.
 */
object DailyLimitPolicy {

    /** The strict slider range used by the limit UI and update rule. */
    const val STRICT_MAX_LIMIT = 120

    /** Returns whether the count has reached [dailyLimit] (zero is never a valid limit). */
    fun shouldBlock(count: Int, dailyLimit: Int): Boolean =
        count >= dailyLimit.coerceAtLeast(1)

    /**
     * Strict limit update rule: once today's count has already reached the current limit,
     * raising the limit is rejected so the user cannot bypass the block. Lowering is allowed.
     */
    fun canUpdateDailyLimit(currentLimit: Int, nextLimit: Int, count: Int): Boolean {
        if (nextLimit < 1 || nextLimit > STRICT_MAX_LIMIT) return false
        val reached = shouldBlock(count, currentLimit)
        return !(reached && nextLimit > currentLimit)
    }
}
