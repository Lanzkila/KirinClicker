package com.kirin.clicker.app.accessibility

import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Context
import android.provider.Settings
import android.view.accessibility.AccessibilityManager

/**
 * Reads the three independent conditions required by the Auto Clicker:
 * Android Accessibility enablement, a live service heartbeat, and overlay access.
 *
 * Protected permissions remain under Android/HiOS control. This reader never
 * attempts to grant or bypass them.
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
    const val KEY_SERVICE_ERROR = "accessibility_service_error"

    fun read(context: Context): ClickerAccessibilityStatus {
        val appContext = context.applicationContext
        val expectedComponent = ComponentName(
            appContext,
            ClickAccessibilityService::class.java
        )

        val enabledServices = runCatching {
            Settings.Secure.getString(
                appContext.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
            ).orEmpty()
        }.getOrDefault("")

        val serviceListedAsEnabled = enabledServices
            .split(':')
            .mapNotNull(ComponentName::unflattenFromString)
            .any { it == expectedComponent }

        val serviceReportedByManager = runCatching {
            appContext.getSystemService(AccessibilityManager::class.java)
                ?.getEnabledAccessibilityServiceList(
                    AccessibilityServiceInfo.FEEDBACK_ALL_MASK
                )
                ?.any { serviceInfo ->
                    val service = serviceInfo.resolveInfo?.serviceInfo
                    service != null &&
                        service.packageName == appContext.packageName &&
                        service.name == ClickAccessibilityService::class.java.name
                } ?: false
        }.getOrDefault(false)

        val masterSwitchEnabled = runCatching {
            Settings.Secure.getInt(
                appContext.contentResolver,
                Settings.Secure.ACCESSIBILITY_ENABLED,
                0
            ) == 1
        }.getOrDefault(false)

        val preferences = appContext.getSharedPreferences(
            PREFERENCES_NAME,
            Context.MODE_PRIVATE
        )
        val enabled = masterSwitchEnabled &&
            (serviceListedAsEnabled || serviceReportedByManager)
        val connected = enabled && ClickAccessibilityService.hasLiveConnection()
        val overlayGranted = runCatching {
            Settings.canDrawOverlays(appContext)
        }.getOrDefault(false)

        return ClickerAccessibilityStatus(
            isEnabled = enabled,
            isConnected = connected,
            overlayGranted = overlayGranted,
            lastServiceError = preferences.getString(KEY_SERVICE_ERROR, null)
        )
    }
}