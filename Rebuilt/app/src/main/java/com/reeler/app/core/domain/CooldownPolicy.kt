package com.reeler.app.core.domain

/** Pure wall-clock rules for temporary unlocks. */
object CooldownPolicy {

    /** Returns the absolute unlock expiry using the same millisecond addition as `Prefs`. */
    fun unlockUntil(nowMillis: Long, durationMillis: Long): Long = nowMillis + durationMillis

    /** The unlock is active strictly before its expiry; equality is already expired. */
    fun isUnlocked(nowMillis: Long, unlockedUntilMillis: Long): Boolean =
        nowMillis < unlockedUntilMillis
}
