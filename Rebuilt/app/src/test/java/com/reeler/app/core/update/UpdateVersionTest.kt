package com.reeler.app.core.update

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateVersionTest {

    @Test
    fun `parses tags with v prefix and prerelease suffix`() {
        assertEquals(listOf(1, 2, 3), UpdateVersion.parse("v1.2.3"))
        assertEquals(listOf(1, 2, 3), UpdateVersion.parse("1.2.3-beta.1"))
        assertEquals(listOf(2, 0, 0), UpdateVersion.parse("v2.0.0+build.7"))
    }

    @Test
    fun `pads missing components with zero`() {
        assertEquals(listOf(1, 2, 0), UpdateVersion.parse("1.2"))
        assertEquals(listOf(3, 0, 0), UpdateVersion.parse("3"))
    }

    @Test
    fun `rejects unparseable versions`() {
        assertNull(UpdateVersion.parse("nightly"))
        assertNull(UpdateVersion.parse(""))
        assertNull(UpdateVersion.parse(null))
    }

    @Test
    fun `detects newer versions only when strictly greater`() {
        assertTrue(UpdateVersion.isNewer("v1.2.0", "1.1.0"))
        assertTrue(UpdateVersion.isNewer("1.1.1", "1.1.0"))
        assertFalse(UpdateVersion.isNewer("v1.1.0", "1.1.0"))
        assertFalse(UpdateVersion.isNewer("1.0.9", "1.1.0"))
        assertFalse(UpdateVersion.isNewer("not-a-version", "1.1.0"))
    }

    @Test
    fun `normalizes release tags for display`() {
        assertEquals("1.1.0", UpdateVersion.normalize("v1.1.0"))
        assertEquals("1.2.3", UpdateVersion.normalize("1.2.3-rc1"))
        assertEquals("1.0.0", UpdateVersion.normalize("1"))
    }
}
