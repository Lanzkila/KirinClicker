package com.kirin.clicker.app.accessibility

/**
 * Pure heartbeat freshness check shared by the Android service and JVM tests.
 */
internal object AccessibilityHeartbeatState {
    fun isAlive(
        connected: Boolean,
        lastHeartbeatAtMillis: Long,
        nowMillis: Long,
        timeoutMillis: Long
    ): Boolean {
        if (!connected || lastHeartbeatAtMillis <= 0L || timeoutMillis < 0L) {
            return false
        }

        val ageMillis = nowMillis - lastHeartbeatAtMillis
        return ageMillis >= 0L && ageMillis <= timeoutMillis
    }
}