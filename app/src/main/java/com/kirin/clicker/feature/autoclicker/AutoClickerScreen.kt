package com.kirin.clicker.feature.autoclicker

import android.content.SharedPreferences
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kirin.clicker.core.ui.KirinPanel

@Composable
fun AutoClickerScreen(
    prefs: SharedPreferences,
    onOpenAccessibility: () -> Unit,
    onOpenOverlayPermission: () -> Unit
) {
    var interval by remember { mutableIntStateOf(prefs.getInt("interval", 500)) }

    LaunchedEffect(interval) {
        prefs.edit().putInt("interval", interval).apply()
    }

    KirinPanel("Tap interval", "Delay between automatic taps") {
        Text("$interval ms", color = Color(0xFF6750A4), fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Slider(
            value = interval.toFloat(),
            onValueChange = { interval = it.toInt() },
            valueRange = 100f..3000f
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Fast · 100 ms", color = Color.Gray, fontSize = 11.sp)
            Text("Slow · 3000 ms", color = Color.Gray, fontSize = 11.sp)
        }
    }

    KirinPanel("Auto tap setup", "Android requires explicit Accessibility permission") {
        Button(onClick = onOpenAccessibility, modifier = Modifier.fillMaxWidth()) {
            androidx.compose.material3.Icon(Icons.Rounded.AccessibilityNew, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Open Accessibility settings")
        }
        OutlinedButton(onClick = onOpenOverlayPermission, modifier = Modifier.fillMaxWidth()) {
            Text("Allow floating control")
        }
        Text(
            "After enabling Kirin Clicker in Accessibility and allowing overlays, its floating panel appears. Start and stop tapping from that panel.",
            color = Color.Gray,
            fontSize = 12.sp
        )
    }
}
