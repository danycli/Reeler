package com.reeler.app.core.domain

import androidx.annotation.StringRes
import com.reeler.app.R

/** Packages watched by ReelsAccessibilityService, as listed in the original manifest. */
object TrackedApps {

    const val INSTAGRAM = "com.instagram.android"
    const val FACEBOOK = "com.facebook.katana"
    const val YOUTUBE = "com.google.android.youtube"
    const val SNAPCHAT = "com.snapchat.android"

    val all = listOf(INSTAGRAM, FACEBOOK, YOUTUBE, SNAPCHAT)

    fun contains(pkg: String?): Boolean = pkg != null && all.contains(pkg)

    @StringRes
    fun labelRes(pkg: String): Int = when (pkg) {
        INSTAGRAM -> R.string.app_instagram
        FACEBOOK -> R.string.app_facebook
        YOUTUBE -> R.string.app_youtube
        SNAPCHAT -> R.string.app_snapchat
        else -> R.string.app_name
    }

    @StringRes
    fun lockedTitleRes(pkg: String): Int = when (pkg) {
        INSTAGRAM -> R.string.block_reels_nfc_intercept_instagram_title
        FACEBOOK -> R.string.block_reels_nfc_intercept_facebook_title
        YOUTUBE -> R.string.block_reels_nfc_intercept_youtube_title
        SNAPCHAT -> R.string.block_reels_nfc_intercept_snapchat_title
        else -> R.string.home_locked_title
    }

    /** Display name for a platform's normal (non-short-video) use, ported from the web app. */
    fun normalSectionName(pkg: String): String = when (pkg) {
        INSTAGRAM -> "Home Feed & DMs"
        FACEBOOK -> "News Feed & Groups"
        YOUTUBE -> "Subscriptions & Search"
        SNAPCHAT -> "Chats & Camera"
        else -> "Normal Use"
    }
}
