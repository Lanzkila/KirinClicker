package com.kirin.clicker.feature.autoclicker

/**
 * A resolution-independent tap target. Coordinates are normalized to the current
 * display bounds so the selected target remains usable after rotation/resolution changes.
 */
enum class TapPosition(
    val storageKey: String,
    val label: String,
    private val horizontalFraction: Float,
    private val verticalFraction: Float
) {
    TOP_LEFT("top_left", "Top left", 0.1f, 0.1f),
    TOP_CENTER("top_center", "Top", 0.5f, 0.1f),
    TOP_RIGHT("top_right", "Top right", 0.9f, 0.1f),
    CENTER_LEFT("center_left", "Left", 0.1f, 0.5f),
    CENTER("center", "Center", 0.5f, 0.5f),
    CENTER_RIGHT("center_right", "Right", 0.9f, 0.5f),
    BOTTOM_LEFT("bottom_left", "Bottom left", 0.1f, 0.9f),
    BOTTOM_CENTER("bottom_center", "Bottom", 0.5f, 0.9f),
    BOTTOM_RIGHT("bottom_right", "Bottom right", 0.9f, 0.9f);

    fun resolve(widthPx: Int, heightPx: Int): TapPoint {
        val maxX = (widthPx - 1).coerceAtLeast(0)
        val maxY = (heightPx - 1).coerceAtLeast(0)
        return TapPoint(
            x = (maxX * horizontalFraction).coerceIn(0f, maxX.toFloat()),
            y = (maxY * verticalFraction).coerceIn(0f, maxY.toFloat())
        )
    }

    companion object {
        fun fromStorageKey(value: String?): TapPosition =
            values().firstOrNull { it.storageKey == value } ?: CENTER
    }
}

data class TapPoint(val x: Float, val y: Float)

object AutoClickerPreferenceKeys {
    const val INTERVAL_MS = "interval"
    const val TAP_POSITION = "tap_position"
    const val PANEL_X = "panel_x"
    const val PANEL_Y = "panel_y"
}