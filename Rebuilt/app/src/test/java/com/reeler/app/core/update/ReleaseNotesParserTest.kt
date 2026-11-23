package com.reeler.app.core.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReleaseNotesParserTest {

    @Test
    fun `falls back when the body is empty`() {
        assertEquals(ReleaseNotesParser.FALLBACK, ReleaseNotesParser.extractSummary(null))
        assertEquals(ReleaseNotesParser.FALLBACK, ReleaseNotesParser.extractSummary("   "))
    }

    @Test
    fun `keeps bullets and strips markdown`() {
        val body = """
            ## Reeler 1.2.0

            - **Faster** counting on cold start
            - New pill placement options
            - Fixed a crash on Android 12
            - Shorter settings list
            - This fifth line is beyond the limit
        """.trimIndent()

        val summary = ReleaseNotesParser.extractSummary(body)

        assertEquals(4, summary.size)
        assertEquals("Faster counting on cold start", summary[0])
        assertTrue(summary.contains("Fixed a crash on Android 12"))
        assertEquals("Shorter settings list", summary[3])
    }

    @Test
    fun `removes links, pr numbers and author handles`() {
        val body = "- Add update checks by @danycli in https://github.com/danycli/Reeler/pull/12 (#12)"

        assertEquals(listOf("Add update checks"), ReleaseNotesParser.extractSummary(body))
    }

    @Test
    fun `prefers the structured update block`() {
        val body = """
            <!-- update
            en: Background update checks
            en: Verified APK downloads
            -->
            - ignored bullet
        """.trimIndent()

        assertEquals(
            listOf("Background update checks", "Verified APK downloads"),
            ReleaseNotesParser.extractSummary(body),
        )
    }

    @Test
    fun `skips headings, rules and changelog noise`() {
        val body = """
            # Release

            ---

            Full Changelog: https://example.com/compare

            The app now checks GitHub releases before installing anything.
        """.trimIndent()

        assertEquals(
            listOf("The app now checks GitHub releases before installing anything."),
            ReleaseNotesParser.extractSummary(body),
        )
    }
}
