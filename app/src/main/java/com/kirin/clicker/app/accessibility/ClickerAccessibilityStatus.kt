package com.kirin.clicker.app.accessibility

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager

/**
 * Reads the three independent conditions required by the Auto Clicker:
 * the Android accessibility switch, a live service heartbeat, and overlay access.
 *
 * Android/HiOS owns the protected Accessibility and overlay permissions. This
 * class only reads their state; it never attempts to grant or bypass them.
 */
data class ClickerAccessibilityStatus(
    val isEnabled: Boolean,
    val isConnected: Boolean,
    val overlayGranted: Boolean,
    val lastServiceError: String?
) {
    val isReady: Boolean
        get() = isEnabled && isConnected && overlayGranted
}

object ClickerAccessibilityStatusReader {
    const val PREFERENCES_NAME = "kirin_clicker"
    const val KEY_SERVICE_CONNECTED = "accessibility_service_connected"
    const val KEY_SERVICE_HEARTBEAT = "accessibility_service_heartbeat"
    const val KEY_SERVICE_ERROR = "accessibility_service_error"
    const val HEARTBEAT_TIMEOUT_MS = 15_000L

    fun read(context: Context): ClickerAccessibilityStatus {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ).orEmpty()

        val expectedComponent = ComponentName(
            context,
            ClickAccessibilityService::class.java
        )

        val serviceListedAsEnabled = enabledServices
            .split(':')
            .mapNotNull { ComponentName.unflattenFromString(it) }
            .any { it == expectedComponent }

        val manager = context.getSystemService(Context.ACCESSIBILITY_SERVICE) as AccessibilityManager
        val serviceReportedByManager = runCatching {
            manager.getEnabledAccessibilityServiceList(
                AccessibilityServiceInfo.FEEDBACK_ALL_MASK
            ).any { serviceInfo ->
                val service = serviceInfo.resolveInfo.serviceInfo
                service.packageName == context.packageName &&
                    service.name == ClickAccessibilityService::class.java.name
            }
        }.getOrDefault(false)

        val masterSwitchEnabled = runCatching {
            Settings.Secure.getInt(
                context.contentResolver,
                Settings.Secure.ACCESSIBILITY_ENABLED,
                0
            ) == 1
        }.getOrDefault(false)

        val preferences = context.getSharedPreferences(
            PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        val heartbeat = preferences.getLong(KEY_SERVICE_HEARTBEAT, 0L)
        val heartbeatAge = System.currentTimeMillis() - heartbeat
        val heartbeatIsFresh = heartbeat > 0L &&
            heartbeatAge >= 0L && heartbeatAge <= HEARTBEAT_TIMEOUT_MS

        val enabled = masterSwitchEnabled && (serviceListedAsEnabled || serviceReportedByManager)
        val connected = enabled &&
            preferences.getBoolean(KEY_SERVICE_CONNECTED, false) &&
            heartbeatIsFresh

        return ClickerAccessibilityStatus(
            isEnabled = enabled,
            isConnected = connected,
            overlayGranted = Settings.canDrawOverlays(context),
            lastServiceError = preferences.getString(KEY_SERVICE_ERROR, null)
        )
    }
}
