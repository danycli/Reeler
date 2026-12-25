package com.reeler.app.core.domain

/** The platforms ReelsAccessibilityService guards. */
object TrackedApps {

    const val INSTAGRAM = "com.instagram.android"
    const val FACEBOOK = "com.facebook.katana"
    const val YOUTUBE = "com.google.android.youtube"
    const val SNAPCHAT = "com.snapchat.android"

    val all = listOf(INSTAGRAM, FACEBOOK, YOUTUBE, SNAPCHAT)

    /** Rebuilt YouTube clients keep YouTube's layout and view ids, so they count as YouTube. */
    private val aliases = mapOf(
        "app.morphe.android.youtube" to YOUTUBE,
        "app.revanced.android.youtube" to YOUTUBE,
    )

    /** Every package whose presence means the platform is on this phone. */
    fun packagesFor(app: String): List<String> = listOf(app) + aliases.filterValues { it == app }.keys

    /** The platform a package belongs to, or null when Reeler does not guard it. */
    fun platformOf(pkg: String?): String? = when {
        pkg == null -> null
        pkg in all -> pkg
        else -> aliases[pkg]
    }

    /** Display name for a platform's normal (non-short-video) use. */
    fun normalSectionName(pkg: String): String = when (pkg) {
        INSTAGRAM -> "Home feed and DMs"
        FACEBOOK -> "News feed and groups"
        YOUTUBE -> "Videos and search"
        SNAPCHAT -> "Chats and camera"
        else -> "Everything else"
    }
}
