package com.kirin.clicker.app.accessibility

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.graphics.PixelFormat
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.kirin.clicker.core.automation.AutoClickerPreferenceKeys
import com.kirin.clicker.core.automation.TapPosition
import kotlin.math.abs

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
    private var tapPosition = TapPosition.CENTER
    private var gestureGeneration = 0

    private val heartbeat = object : Runnable {
        override fun run() {
            if (!serviceConnected) return

            lastHeartbeatAtMillis = SystemClock.elapsedRealtime()
            handler.postDelayed(this, HEARTBEAT_INTERVAL_MS)
        }
    }

    private val tapLoop = Runnable {
        dispatchTap()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()

        serviceConnected = true
        connectedService = true
        intervalMs = servicePreferences.getInt(AutoClickerPreferenceKeys.INTERVAL_MS, 500)
            .toLong()
            .coerceIn(MIN_INTERVAL_MS, MAX_INTERVAL_MS)
        tapPosition = TapPosition.fromStorageKey(
            servicePreferences.getString(AutoClickerPreferenceKeys.TAP_POSITION, null)
        )
        lastHeartbeatAtMillis = SystemClock.elapsedRealtime()
        servicePreferences.edit()
            .remove(ClickerAccessibilityStatusReader.KEY_SERVICE_ERROR)
            .apply()

        handler.removeCallbacks(heartbeat)
        handler.post(heartbeat)
        showFloatingPanel()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.packageName?.toString() == packageName) {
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

    private fun dispatchTap() {
        if (!running || !serviceConnected) return

        val metrics = resources.displayMetrics
        val point = tapPosition.resolve(metrics.widthPixels, metrics.heightPixels)
        val path = Path().apply {
            moveTo(point.x, point.y)
        }
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, TAP_DURATION_MS))
            .build()
        val generation = gestureGeneration

        val callback = object : GestureResultCallback() {
            override fun onCompleted(gestureDescription: GestureDescription?) {
                if (running && serviceConnected && generation == gestureGeneration) {
                    handler.postDelayed(tapLoop, (intervalMs - TAP_DURATION_MS).coerceAtLeast(0L))
                }
            }

            override fun onCancelled(gestureDescription: GestureDescription?) {
                if (running && serviceConnected && generation == gestureGeneration) {
                    recordServiceError(ERROR_GESTURE_CANCELLED)
                    stopTapping()
                }
            }
        }

        val accepted = runCatching {
            dispatchGesture(gesture, callback, handler)
        }.getOrDefault(false)

        if (!accepted && running && generation == gestureGeneration) {
            recordServiceError(ERROR_GESTURE_REJECTED)
            stopTapping()
        }
    }

    private fun showFloatingPanel() {
        if (panel != null) return

        if (!Settings.canDrawOverlays(this)) {
            recordServiceError(ERROR_OVERLAY_PERMISSION_REQUIRED)
            return
        }

        var activeManager: WindowManager? = null
        var activePanel: LinearLayout? = null

        try {
            val manager = getSystemService(WINDOW_SERVICE) as WindowManager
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
            val targetLabel = TextView(this).apply {
                text = "Tap target: " + tapPosition.label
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
                        startTapping(targetLabel, this)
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
            container.addView(targetLabel)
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
                x = servicePreferences.getInt(AutoClickerPreferenceKeys.PANEL_X, 18)
                    .coerceAtLeast(0)
                y = servicePreferences.getInt(AutoClickerPreferenceKeys.PANEL_Y, 120)
                    .coerceAtLeast(0)
            }

            manager.addView(container, params)
            activeManager = manager
            activePanel = container
            windowManager = manager
            panel = container
            attachPanelDragHandle(title, container, params)

            container.post {
                if (panel === container) {
                    clampPanelPosition(container, params)
                    runCatching {
                        manager.updateViewLayout(container, params)
                    }.onFailure {
                        recordServiceError(ERROR_OVERLAY_RUNTIME_FAILURE)
                        removeFloatingPanel()
                    }
                }
            }

            servicePreferences.edit()
                .remove(ClickerAccessibilityStatusReader.KEY_SERVICE_ERROR)
                .apply()
        } catch (exception: SecurityException) {
            cleanupFailedPanel(activeManager, activePanel)
            recordServiceError(ERROR_OVERLAY_SECURITY_EXCEPTION)
        } catch (exception: WindowManager.BadTokenException) {
            cleanupFailedPanel(activeManager, activePanel)
            recordServiceError(ERROR_OVERLAY_WINDOW_REJECTED)
        } catch (exception: RuntimeException) {
            cleanupFailedPanel(activeManager, activePanel)
            recordServiceError(ERROR_OVERLAY_RUNTIME_FAILURE)
        }
    }

    private fun cleanupFailedPanel(
        manager: WindowManager?,
        failedPanel: LinearLayout?
    ) {
        if (failedPanel != null) {
            runCatching { manager?.removeViewImmediate(failedPanel) }
            if (panel === failedPanel) {
                panel = null
            }
        }
        if (windowManager === manager) {
            windowManager = null
        }
    }

    private fun startTapping(targetLabel: TextView, startButton: Button) {
        if (!serviceConnected) {
            recordServiceError(ERROR_SERVICE_NOT_CONNECTED)
            return
        }
        if (!Settings.canDrawOverlays(this)) {
            recordServiceError(ERROR_OVERLAY_PERMISSION_REQUIRED)
            return
        }

        intervalMs = servicePreferences.getInt(AutoClickerPreferenceKeys.INTERVAL_MS, 500)
            .toLong()
            .coerceIn(MIN_INTERVAL_MS, MAX_INTERVAL_MS)
        tapPosition = TapPosition.fromStorageKey(
            servicePreferences.getString(AutoClickerPreferenceKeys.TAP_POSITION, null)
        )

        servicePreferences.edit()
            .remove(ClickerAccessibilityStatusReader.KEY_SERVICE_ERROR)
            .apply()

        gestureGeneration += 1
        running = true
        startButton.text = "Stop"
        targetLabel.text = "Tap target: " + tapPosition.label + " · " + intervalMs + "ms"
        handler.removeCallbacks(tapLoop)
        handler.post(tapLoop)
    }

    private fun attachPanelDragHandle(
        handle: View,
        container: LinearLayout,
        params: WindowManager.LayoutParams
    ) {
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        var startRawX = 0f
        var startRawY = 0f
        var startX = 0
        var startY = 0
        var dragging = false

        handle.setOnTouchListener { _, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startRawX = event.rawX
                    startRawY = event.rawY
                    startX = params.x
                    startY = params.y
                    dragging = false
                    true
                }

                MotionEvent.ACTION_MOVE -> {
                    val deltaX = startRawX - event.rawX
                    val deltaY = event.rawY - startRawY
                    if (!dragging &&
                        (abs(deltaX) > touchSlop || abs(deltaY) > touchSlop)
                    ) {
                        dragging = true
                    }
                    if (dragging) {
                        params.x = startX + deltaX.toInt()
                        params.y = startY + deltaY.toInt()
                        clampPanelPosition(container, params)
                        runCatching {
                            windowManager?.updateViewLayout(container, params)
                        }.onFailure {
                            recordServiceError(ERROR_OVERLAY_RUNTIME_FAILURE)
                        }
                    }
                    true
                }

                MotionEvent.ACTION_UP -> {
                    if (dragging) {
                        servicePreferences.edit()
                            .putInt(AutoClickerPreferenceKeys.PANEL_X, params.x)
                            .putInt(AutoClickerPreferenceKeys.PANEL_Y, params.y)
                            .apply()
                    }
                    true
                }

                MotionEvent.ACTION_CANCEL -> {
                    dragging = false
                    true
                }

                else -> false
            }
        }
    }

    private fun clampPanelPosition(
        container: View,
        params: WindowManager.LayoutParams
    ) {
        val metrics = resources.displayMetrics
        val maxX = (metrics.widthPixels - container.width).coerceAtLeast(0)
        val maxY = (metrics.heightPixels - container.height).coerceAtLeast(0)
        params.x = params.x.coerceIn(0, maxX)
        params.y = params.y.coerceIn(0, maxY)
    }

    private fun recordServiceError(error: String) {
        servicePreferences.edit()
            .putString(ClickerAccessibilityStatusReader.KEY_SERVICE_ERROR, error)
            .apply()
    }

    private fun stopTapping() {
        running = false
        gestureGeneration += 1
        handler.removeCallbacks(tapLoop)
        panel?.let { view ->
            (view.getChildAt(2) as? Button)?.text = "Start"
        }
    }

    private fun removeFloatingPanel() {
        stopTapping()
        val currentPanel = panel
        panel = null
        if (currentPanel != null) {
            try {
                windowManager?.removeView(currentPanel)
            } catch (_: IllegalArgumentException) {
                // The view was already detached by the system.
            } catch (_: WindowManager.BadTokenException) {
                // The overlay window is no longer valid.
            } finally {
                windowManager = null
            }
        }
    }

    companion object {
        @Volatile
        private var connectedService = false

        @Volatile
        private var lastHeartbeatAtMillis = 0L

        fun hasLiveConnection(nowMillis: Long = SystemClock.elapsedRealtime()): Boolean {
            return AccessibilityHeartbeatState.isAlive(
                connected = connectedService,
                lastHeartbeatAtMillis = lastHeartbeatAtMillis,
                nowMillis = nowMillis,
                timeoutMillis = CONNECTION_TIMEOUT_MS
            )
        }

        const val CONNECTION_TIMEOUT_MS = 15_000L
        const val HEARTBEAT_INTERVAL_MS = 4_000L
        const val TAP_DURATION_MS = 45L
        const val MIN_INTERVAL_MS = 100L
        const val MAX_INTERVAL_MS = 3_000L

        const val ERROR_GESTURE_REJECTED = "GESTURE_REJECTED"
        const val ERROR_GESTURE_CANCELLED = "GESTURE_CANCELLED"
        const val ERROR_SERVICE_NOT_CONNECTED = "SERVICE_NOT_CONNECTED"
        const val ERROR_OVERLAY_PERMISSION_REQUIRED = "OVERLAY_PERMISSION_REQUIRED"
        const val ERROR_OVERLAY_SECURITY_EXCEPTION = "OVERLAY_SECURITY_EXCEPTION"
        const val ERROR_OVERLAY_WINDOW_REJECTED = "OVERLAY_WINDOW_REJECTED"
        const val ERROR_OVERLAY_RUNTIME_FAILURE = "OVERLAY_RUNTIME_FAILURE"
    }
}