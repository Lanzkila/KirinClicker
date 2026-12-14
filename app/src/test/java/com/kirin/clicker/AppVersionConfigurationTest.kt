package com.kirin.clicker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppVersionConfigurationTest {
    @Test
    fun debugBuildUsesTheExpectedVersionName() {
        assertEquals("1.0.1", BuildConfig.VERSION_NAME)
    }

    @Test
    fun debugBuildUsesTheExpectedStableVersionCode() {
        assertEquals(100_010_400, BuildConfig.VERSION_CODE)
        assertTrue(BuildConfig.VERSION_CODE > 0)
    }
}
