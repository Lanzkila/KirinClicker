package com.kirin.clicker.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/** Android system integration for the optional floating auto-tap controller. */
class ClickAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private val servicePreferences by lazy {
        getSharedPreferences(
            ClickerAccessibilityStatusReader.PREFERENCES_NAME,
            MODE_PRIVATE
        )
    }

    private var windowManager: WindowManager? = null
    private var panel: LinearLayout? = null
    private var running = false
    private var serviceConnected = false
    private var panelHiddenByUser = false
    private var intervalMs = 500L

    private val heartbeat = object : Runnable {
        override fun run() {
            if (!serviceConnected) return

            lastHeartbeatAtMillis = System.currentTimeMillis()
            handler.postDelayed(this, HEARTBEAT_INTERVAL_MS)
        }
    }

    private val tapLoop = object : Runnable {
        override fun run() {
            if (!running || !serviceConnected) return

            val metrics = resources.displayMetrics
            val path = Path().apply {
                moveTo(metrics.widthPixels / 2f, metrics.heightPixels / 2f)
            }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, TAP_DURATION_MS))
                .build()

            val accepted = dispatchGesture(gesture, null, handler)
            if (!accepted) {
                servicePreferences.edit()
                    .putString(
                        ClickerAccessibilityStatusReader.KEY_SERVICE_ERROR,
                        ERROR_GESTURE_REJECTED
                    )
                    .apply()
                stopTapping()
                return
            }

            handler.postDelayed(this, intervalMs)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()

        serviceConnected = true
        connectedService = true
        lastHeartbeatAtMillis = System.currentTimeMillis()
        servicePreferences.edit()
            .remove(ClickerAccessibilityStatusReader.KEY_SERVICE_ERROR)
            .apply()

        handler.removeCallbacks(heartbeat)
        handler.post(heartbeat)

        showFloatingPanel()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.packageName?.toString() == packageName) {
            panelHiddenByUser = false
        }

        if (panel == null && !panelHiddenByUser && Settings.canDrawOverlays(this)) {
            showFloatingPanel()
        }
    }

    override fun onInterrupt() {
        stopTapping()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        disconnectService()
        removeFloatingPanel()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        disconnectService()
        removeFloatingPanel()
        super.onDestroy()
    }

    private fun disconnectService() {
        serviceConnected = false
        connectedService = false
        lastHeartbeatAtMillis = 0L
        handler.removeCallbacks(heartbeat)
        stopTapping()
    }

    private fun showFloatingPanel() {
        if (panel != null) return

        if (!Settings.canDrawOverlays(this)) {
            servicePreferences.edit()
                .putString(
                    ClickerAccessibilityStatusReader.KEY_SERVICE_ERROR,
                    ERROR_OVERLAY_PERMISSION_REQUIRED
                )
                .apply()
            return
        }

        try {
            windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(14, 12, 14, 12)
                setBackgroundColor(0xEE211B2B.toInt())
            }
            val title = TextView(this).apply {
                text = "Kirin Clicker"
                textSize = 14f
                setTextColor(0xFFFFFFFF.toInt())
                setPadding(4, 2, 4, 8)
            }
            val speed = TextView(this).apply {
                text = "Tap: center of screen"
                textSize = 11f
                setTextColor(0xFFD0BCFF.toInt())
                setPadding(4, 0, 4, 8)
            }
            val start = Button(this).apply {
                text = "Start"
                setOnClickListener {
                    if (running) {
                        stopTapping()
                    } else {
                        if (!serviceConnected || !Settings.canDrawOverlays(this@ClickAccessibilityService)) {
                            return@setOnClickListener
                        }

                        val prefs = getSharedPreferences(
                            ClickerAccessibilityStatusReader.PREFERENCES_NAME,
                            MODE_PRIVATE
                        )
                        intervalMs = prefs.getInt("interval", 500)
                            .toLong()
                            .coerceIn(MIN_INTERVAL_MS, MAX_INTERVAL_MS)

                        servicePreferences.edit()
                            .remove(ClickerAccessibilityStatusReader.KEY_SERVICE_ERROR)
                            .apply()

                        running = true
                        text = "Stop"
                        handler.removeCallbacks(tapLoop)
                        handler.post(tapLoop)
                    }
                }
            }
            val close = Button(this).apply {
                text = "Hide"
                setOnClickListener {
                    panelHiddenByUser = true
                    removeFloatingPanel()
                }
            }

            container.addView(title)
            container.addView(speed)
            container.addView(start)
            container.addView(close)

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.END
                x = 18
                y = 120
            }

            windowManager?.addView(container, params)
            panel = container
            servicePreferences.edit()
                .remove(ClickerAccessibilityStatusReader.KEY_SERVICE_ERROR)
                .apply()
        } catch (exception: SecurityException) {
            recordServiceError(ERROR_OVERLAY_SECURITY_EXCEPTION)
        } catch (exception: WindowManager.BadTokenException) {
            recordServiceError(ERROR_OVERLAY_WINDOW_REJECTED)
        } catch (exception: RuntimeException) {
            recordServiceError(ERROR_OVERLAY_RUNTIME_FAILURE)
        }
    }

    private fun recordServiceError(error: String) {
        servicePreferences.edit()
            .putString(ClickerAccessibilityStatusReader.KEY_SERVICE_ERROR, error)
            .apply()
        panel = null
    }

    private fun stopTapping() {
        running = false
        handler.removeCallbacks(tapLoop)
        panel?.let { view ->
            (view.getChildAt(2) as? Button)?.text = "Start"
        }
    }

    private fun removeFloatingPanel() {
        stopTapping()
        panel?.let { view ->
            try {
                windowManager?.removeView(view)
            } catch (_: IllegalArgumentException) {
                // The view was already detached by the system.
            } catch (_: WindowManager.BadTokenException) {
                // The overlay window is no longer valid.
            }
        }
        panel = null
    }

    private companion object {
        @Volatile
        private var connectedService = false

        @Volatile
        private var lastHeartbeatAtMillis = 0L

        fun hasLiveConnection(nowMillis: Long = System.currentTimeMillis()): Boolean {
            val age = nowMillis - lastHeartbeatAtMillis
            return connectedService &&
                lastHeartbeatAtMillis > 0L &&
                age >= 0L &&
                age <= CONNECTION_TIMEOUT_MS
        }

        const val CONNECTION_TIMEOUT_MS = 15_000L
        const val HEARTBEAT_INTERVAL_MS = 4_000L
        const val TAP_DURATION_MS = 45L
        const val MIN_INTERVAL_MS = 100L
        const val MAX_INTERVAL_MS = 3_000L

        const val ERROR_GESTURE_REJECTED = "GESTURE_REJECTED"
        const val ERROR_OVERLAY_PERMISSION_REQUIRED = "OVERLAY_PERMISSION_REQUIRED"
        const val ERROR_OVERLAY_SECURITY_EXCEPTION = "OVERLAY_SECURITY_EXCEPTION"
        const val ERROR_OVERLAY_WINDOW_REJECTED = "OVERLAY_WINDOW_REJECTED"
        const val ERROR_OVERLAY_RUNTIME_FAILURE = "OVERLAY_RUNTIME_FAILURE"
    }
}
