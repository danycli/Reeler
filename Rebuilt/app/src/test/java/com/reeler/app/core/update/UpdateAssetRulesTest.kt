package com.reeler.app.core.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateAssetRulesTest {

    @Test
    fun `prefers the release apk and ignores non-apk assets`() {
        assertTrue(UpdateService.apkPriority("Reeler-1.2.0-release.apk") > UpdateService.apkPriority("Reeler-universal.apk"))
        assertTrue(UpdateService.apkPriority("Reeler-universal.apk") > UpdateService.apkPriority("Reeler-1.2.0.apk"))
        assertEquals(-1, UpdateService.apkPriority("KanbanCardsSetup.exe"))
        assertEquals(-1, UpdateService.apkPriority("SHA256SUMS"))
        assertEquals(-1, UpdateService.apkPriority("apk-checksum.apk"))
    }

    @Test
    fun `recognizes checksum assets`() {
        assertTrue(UpdateService.isChecksumAsset("SHA256SUMS"))
        assertTrue(UpdateService.isChecksumAsset("sha256sums.txt"))
        assertTrue(UpdateService.isChecksumAsset("checksums.txt"))
        assertTrue(UpdateService.isChecksumAsset("Reeler-1.2.0.apk.sha256"))
        assertFalse(UpdateService.isChecksumAsset("Reeler-1.2.0.apk"))
    }

    @Test
    fun `reads the matching line out of a checksum file`() {
        val sums = """
            # release hashes
            aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa  Other-1.0.apk
            BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB *Reeler-1.2.0.apk
        """.trimIndent()

        assertEquals(
            "bbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbbb",
            UpdateService.parseChecksum(sums, "Reeler-1.2.0.apk"),
        )
        assertNull(UpdateService.parseChecksum(sums, "Missing-9.9.apk"))
        assertNull(UpdateService.parseChecksum(null, "Reeler-1.2.0.apk"))
    }

    @Test
    fun `accepts a bare hash line`() {
        val hash = "c".repeat(64)
        assertEquals(hash, UpdateService.parseChecksum(hash, "anything.apk"))
    }
}
