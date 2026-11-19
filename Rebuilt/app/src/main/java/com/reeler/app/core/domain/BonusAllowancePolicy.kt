package com.reeler.app.core.domain

/** Pure rules for day-scoped bonus reels and their effect on the daily limit. */
object BonusAllowancePolicy {

    /** Hides a stored allowance when it belongs to a different epoch day. */
    fun allowanceForDay(storedAllowance: Int, storedEpochDay: Long, currentEpochDay: Long): Int =
        if (storedEpochDay == currentEpochDay) storedAllowance else 0

    /** Adds an allowance adjustment and applies the existing nonnegative floor. */
    fun addAllowance(currentAllowance: Int, adjustment: Int): Int =
        (currentAllowance + adjustment).coerceAtLeast(0)

    /** Combines the configured daily limit and visible bonus allowance. */
    fun effectiveLimit(configuredLimit: Int, bonusAllowance: Int): Int =
        configuredLimit + bonusAllowance
}
