package com.kirin.clicker.app.accessibility

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccessibilityHeartbeatStateTest {
    @Test
    fun freshHeartbeatMeansLiveConnection() {
        assertTrue(
            AccessibilityHeartbeatState.isAlive(
                connected = true,
                lastHeartbeatAtMillis = 10_000L,
                nowMillis = 15_000L,
                timeoutMillis = 15_000L
            )
        )
    }

    @Test
    fun expiredHeartbeatIsDisconnected() {
        assertFalse(
            AccessibilityHeartbeatState.isAlive(
                connected = true,
                lastHeartbeatAtMillis = 10_000L,
                nowMillis = 25_001L,
                timeoutMillis = 15_000L
            )
        )
    }

    @Test
    fun futureHeartbeatIsRejected() {
        assertFalse(
            AccessibilityHeartbeatState.isAlive(
                connected = true,
                lastHeartbeatAtMillis = 20_000L,
                nowMillis = 19_999L,
                timeoutMillis = 15_000L
            )
        )
    }

    @Test
    fun disconnectedServiceNeverLooksAlive() {
        assertFalse(
            AccessibilityHeartbeatState.isAlive(
                connected = false,
                lastHeartbeatAtMillis = 10_000L,
                nowMillis = 10_001L,
                timeoutMillis = 15_000L
            )
        )
    }

    @Test
    fun missingHeartbeatIsDisconnected() {
        assertFalse(
            AccessibilityHeartbeatState.isAlive(
                connected = true,
                lastHeartbeatAtMillis = 0L,
                nowMillis = 10_000L,
                timeoutMillis = 15_000L
            )
        )
    }
}