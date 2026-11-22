package com.reeler.app.core.domain

data class ReelProjections(
    val daily: Int,
    val weekly: Int,
    val monthly: Int,
    val yearly: Int,
    val weeklyHours: Double,
    val monthlyHours: Double,
    val yearlyHours: Double,
    val yearlyDays: Double,
)

/** Reel-count projections and duration formatting ported from the web Reeler app. */
object ReelProjectionsPolicy {
    const val SECONDS_PER_REEL = 40

    fun calculate(dailyReels: Int): ReelProjections {
        val safeDaily = dailyReels.coerceAtLeast(0)
        val weekly = safeDaily * 7
        val monthly = safeDaily * 30
        val yearly = safeDaily * 365
        val weeklyHours = toHours(weekly)
        val monthlyHours = toHours(monthly)
        val yearlyHours = toHours(yearly)
        return ReelProjections(
            daily = safeDaily,
            weekly = weekly,
            monthly = monthly,
            yearly = yearly,
            weeklyHours = weeklyHours,
            monthlyHours = monthlyHours,
            yearlyHours = yearlyHours,
            yearlyDays = round1(yearlyHours / 24.0),
        )
    }

    /** Formats whole minutes as `"N min"`, `"N hr"`, or `"Nh Mm"`. */
    fun formatDurationMinutes(totalMinutes: Int): String {
        val safe = totalMinutes.coerceAtLeast(0)
        if (safe < 60) return "$safe min"
        val hours = safe / 60
        val mins = safe % 60
        return if (mins == 0) "$hours hr" else "${hours}h ${mins}m"
    }

    private fun toHours(reels: Int): Double = round1(reels.toDouble() * SECONDS_PER_REEL / 3600.0)

    private fun round1(value: Double): Double = Math.round(value * 10.0) / 10.0
}
