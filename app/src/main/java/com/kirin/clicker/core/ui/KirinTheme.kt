package com.kirin.clicker.core.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KirinColors = lightColorScheme(
    primary = Color(0xFF6750A4),
    secondary = Color(0xFF625B71),
    background = Color(0xFFF7F5FB),
    surface = Color.White
)

@Composable
fun KirinTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = KirinColors, content = content)
}
