package com.kirin.clicker.app.accessibility

/**
 * Pure heartbeat freshness check shared by the Android service and JVM tests.
 * Callers use elapsed-realtime timestamps so user clock changes cannot fake a
 * live connection or expire a healthy service.
 */
internal object AccessibilityHeartbeatState {
    fun isAlive(
        connected: Boolean,
        lastHeartbeatAtMillis: Long,
        nowMillis: Long,
        timeoutMillis: Long
    ): Boolean {
        if (!connected ||
            lastHeartbeatAtMillis <= 0L ||
            nowMillis < lastHeartbeatAtMillis ||
            timeoutMillis < 0L
        ) {
            return false
        }

        return nowMillis - lastHeartbeatAtMillis <= timeoutMillis
    }
}