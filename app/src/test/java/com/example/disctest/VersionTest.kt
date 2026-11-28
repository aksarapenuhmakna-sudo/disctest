package com.example.disctest

import com.example.disctest.update.Version
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VersionTest {
    @Test
    fun versiBaruTerdeteksi() {
        assertTrue(Version.isNewer("v1.1", "1.0"))
        assertTrue(Version.isNewer("1.0.1", "1.0"))
        assertTrue(Version.isNewer("v2.0", "1.9.9"))
        assertTrue(Version.isNewer("v1.10", "1.9"))
    }

    @Test
    fun versiSamaAtauLebihLamaDiabaikan() {
        assertFalse(Version.isNewer("v1.0", "1.0"))
        assertFalse(Version.isNewer("1.0.0", "1.0"))
        assertFalse(Version.isNewer("v1.0", "1.1"))
    }
}
