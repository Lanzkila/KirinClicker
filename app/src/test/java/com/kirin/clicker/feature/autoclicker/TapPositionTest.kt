package com.kirin.clicker.feature.autoclicker

import org.junit.Assert.assertEquals
import org.junit.Test

class TapPositionTest {
    @Test
    fun centerResolvesAgainstCurrentDisplayBounds() {
        val point = TapPosition.CENTER.resolve(widthPx = 1000, heightPx = 2000)

        assertEquals(499.5f, point.x, 0.01f)
        assertEquals(999.5f, point.y, 0.01f)
    }

    @Test
    fun cornersStayInsideDisplayBounds() {
        val topLeft = TapPosition.TOP_LEFT.resolve(widthPx = 720, heightPx = 1600)
        val bottomRight = TapPosition.BOTTOM_RIGHT.resolve(widthPx = 720, heightPx = 1600)

        assertEquals(true, topLeft.x >= 0f && topLeft.x < 720f)
        assertEquals(true, topLeft.y >= 0f && topLeft.y < 1600f)
        assertEquals(true, bottomRight.x >= 0f && bottomRight.x < 720f)
        assertEquals(true, bottomRight.y >= 0f && bottomRight.y < 1600f)
    }

    @Test
    fun invalidDisplayDimensionsAreHandledSafely() {
        val point = TapPosition.BOTTOM_RIGHT.resolve(widthPx = 0, heightPx = -10)

        assertEquals(0f, point.x, 0f)
        assertEquals(0f, point.y, 0f)
    }

    @Test
    fun invalidStoredPositionFallsBackToCenter() {
        assertEquals(TapPosition.CENTER, TapPosition.fromStorageKey("not-a-position"))
        assertEquals(TapPosition.CENTER, TapPosition.fromStorageKey(null))
    }
}