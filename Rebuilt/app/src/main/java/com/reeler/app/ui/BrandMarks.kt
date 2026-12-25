package com.reeler.app.ui

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.reeler.app.R
import com.reeler.app.core.domain.TrackedApps

/** Display names, glyphs and brand colours for the guarded platforms. */
object BrandMarks {

    fun label(pkg: String): String = when (pkg) {
        TrackedApps.INSTAGRAM -> "Instagram Reels"
        TrackedApps.FACEBOOK -> "Facebook Reels"
        TrackedApps.YOUTUBE -> "YouTube Shorts"
        TrackedApps.SNAPCHAT -> "Snapchat Spotlight"
        else -> "Reeler"
    }

    /** The short-video surface a platform hides behind, e.g. "Reels". */
    fun surface(pkg: String): String = when (pkg) {
        TrackedApps.INSTAGRAM -> "Reels"
        TrackedApps.FACEBOOK -> "Reels"
        TrackedApps.YOUTUBE -> "Shorts"
        TrackedApps.SNAPCHAT -> "Spotlight"
        else -> "Short video"
    }

    @DrawableRes
    fun icon(pkg: String): Int = when (pkg) {
        TrackedApps.INSTAGRAM -> R.drawable.ic_brand_instagram
        TrackedApps.FACEBOOK -> R.drawable.ic_brand_facebook
        TrackedApps.YOUTUBE -> R.drawable.ic_brand_youtube
        TrackedApps.SNAPCHAT -> R.drawable.ic_brand_snapchat
        else -> R.drawable.ic_settings
    }

    /** Official brand colours, toned for a dark surface. */
    fun color(pkg: String): Color = when (pkg) {
        TrackedApps.INSTAGRAM -> Color(0xFFFF3D82)
        TrackedApps.FACEBOOK -> Color(0xFF4B8CFF)
        TrackedApps.YOUTUBE -> Color(0xFFFF4A4A)
        TrackedApps.SNAPCHAT -> Color(0xFFFFE420)
        else -> Color(0xFFB69CFF)
    }

    /** Glyph colour on a solid brand badge; Snapchat's yellow needs a dark ghost. */
    fun onColor(pkg: String): Color =
        if (pkg == TrackedApps.SNAPCHAT) Color(0xFF1A1A1A) else Color.White
}
