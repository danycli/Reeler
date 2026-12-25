package com.reeler.app.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TrackedAppsTest {

    @Test
    fun everyGuardedAppIsItsOwnPlatform() {
        TrackedApps.all.forEach { assertEquals(it, TrackedApps.platformOf(it)) }
    }

    @Test
    fun rebuiltYouTubeClientsCountAsYouTube() {
        assertEquals(TrackedApps.YOUTUBE, TrackedApps.platformOf("app.morphe.android.youtube"))
        assertEquals(TrackedApps.YOUTUBE, TrackedApps.platformOf("app.revanced.android.youtube"))
    }

    @Test
    fun otherAppsAreIgnored() {
        assertNull(TrackedApps.platformOf(null))
        assertNull(TrackedApps.platformOf("com.google.android.apps.youtube.music"))
        assertNull(TrackedApps.platformOf("com.whatsapp"))
    }
}
