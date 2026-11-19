package com.reeler.app.core.domain

/** Pure daily-count threshold rule shared by [com.reeler.app.core.data.Prefs] and JVM tests. */
object DailyLimitPolicy {

    /** Returns whether the count has reached [effectiveLimit] while enforcement is active. */
    fun shouldBlock(count: Int, effectiveLimit: Int, enforcementEnabled: Boolean): Boolean =
        enforcementEnabled && count >= effectiveLimit
}
