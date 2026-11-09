package com.kirin.clicker

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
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

class ClickAccessibilityService : AccessibilityService() {
    private val handler = Handler(Looper.getMainLooper())
    private var windowManager: WindowManager? = null
    private var panel: LinearLayout? = null
    private var running = false
    private var intervalMs = 500L

    private val tapLoop = object : Runnable {
        override fun run() {
            if (!running) return
            val metrics = resources.displayMetrics
            val path = Path().apply {
                moveTo(metrics.widthPixels / 2f, metrics.heightPixels / 2f)
            }
            val gesture = GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, 45))
                .build()
            dispatchGesture(gesture, null, handler)
            handler.postDelayed(this, intervalMs)
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        showFloatingPanel()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // If overlay permission is granted after the service is enabled, the next
        // window-state event creates the floating panel without requiring a restart.
        if (panel == null) showFloatingPanel()
    }

    override fun onInterrupt() {
        stopTapping()
    }

    override fun onDestroy() {
        stopTapping()
        removeFloatingPanel()
        super.onDestroy()
    }

    private fun showFloatingPanel() {
        if (!Settings.canDrawOverlays(this) || panel != null) return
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
                    text = "Start"
                } else {
                    val prefs = getSharedPreferences("kirin_clicker", MODE_PRIVATE)
                    intervalMs = prefs.getInt("interval", 500).toLong().coerceIn(100L, 3000L)
                    running = true
                    text = "Stop"
                    handler.post(tapLoop)
                }
            }
        }
        val close = Button(this).apply {
            text = "Hide"
            setOnClickListener { removeFloatingPanel() }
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

        try {
            windowManager?.addView(container, params)
            panel = container
        } catch (_: Exception) {
            panel = null
        }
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
        panel?.let {
            try { windowManager?.removeView(it) } catch (_: Exception) { }
        }
        panel = null
    }
}
