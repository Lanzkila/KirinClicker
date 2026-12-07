package com.kirin.clicker.feature.autoclicker

import android.content.SharedPreferences
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.kirin.clicker.app.accessibility.ClickerAccessibilityStatus
import com.kirin.clicker.core.ui.KirinPanel
import kotlinx.coroutines.delay

@Composable
fun AutoClickerScreen(
    prefs: SharedPreferences,
    accessStatus: ClickerAccessibilityStatus,
    onRefreshAccessStatus: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenOverlayPermission: () -> Unit
) {
    var interval by remember { mutableIntStateOf(prefs.getInt("interval", 500).coerceIn(100, 3000)) }

    LaunchedEffect(interval) {
        prefs.edit().putInt("interval", interval).apply()
    }

    LaunchedEffect(Unit) {
        while (true) {
            onRefreshAccessStatus()
            delay(1_500L)
        }
    }

    val statusTitle = when {
        !accessStatus.isEnabled -> "Accessibility belum diaktifkan"
        !accessStatus.isConnected -> "Accessibility aktif tetapi servis belum connect"
        !accessStatus.overlayGranted -> "Servis connect — overlay belum dibenarkan"
        else -> "Servis connect dan sedia digunakan"
    }

    val statusDescription = when {
        !accessStatus.isEnabled ->
            "Aktifkan Kirin Clicker Auto Tap dalam senarai Accessibility/Downloaded apps. Apabila Android atau HiOS meminta pengesahan Privacy/Accessibility, baca amaran dan tekan Allow hanya untuk membenarkan fungsi auto tap."
        !accessStatus.isConnected ->
            "Suis Accessibility kelihatan aktif, tetapi servis belum menghantar heartbeat. Buka semula tetapan Accessibility, matikan dan hidupkan servis sekali lagi, kemudian sahkan dialog Allow."
        !accessStatus.overlayGranted ->
            "Accessibility sudah connect. Benarkan Kirin Clicker memaparkan floating control di atas aplikasi lain."
        else ->
            "Accessibility dan overlay telah dikesan. Floating control sepatutnya tersedia apabila servis menerima event sistem."
    }

    val statusColor = when {
        accessStatus.isReady -> Color(0xFF2E7D32)
        accessStatus.isEnabled && accessStatus.isConnected -> Color(0xFFB26A00)
        else -> Color(0xFFB3261E)
    }

    val serviceErrorMessage = when (accessStatus.lastServiceError) {
        "OVERLAY_PERMISSION_REQUIRED" ->
            "Sistem belum memberikan kebenaran paparan overlay."
        "OVERLAY_SECURITY_EXCEPTION" ->
            "Android menolak permintaan overlay atas sebab keselamatan."
        "OVERLAY_WINDOW_REJECTED" ->
            "Android menolak floating window. Semak semula kebenaran paparan atas aplikasi lain."
        "OVERLAY_RUNTIME_FAILURE" ->
            "Floating window gagal dimulakan. Tutup dan buka semula aplikasi selepas menyemak permission."
        "GESTURE_REJECTED" ->
            "Android menolak arahan tap. Hentikan auto tap dan sambungkan semula Accessibility."
        else -> null
    }

    KirinPanel("Tap interval", "Delay between automatic taps") {
        Text(
            "$interval ms",
            color = Color(0xFF6750A4),
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
        Slider(
            value = interval.toFloat(),
            onValueChange = { interval = it.toInt().coerceIn(100, 3000) },
            valueRange = 100f..3000f
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Fast · 100 ms", color = Color.Gray, fontSize = 11.sp)
            Text("Slow · 3000 ms", color = Color.Gray, fontSize = 11.sp)
        }
    }

    KirinPanel("Accessibility connection", "Semakan servis, privacy access dan floating permission") {
        Text(
            statusTitle,
            color = statusColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(statusDescription, color = Color.Gray, fontSize = 12.sp)

        if (serviceErrorMessage != null) {
            Text(
                serviceErrorMessage,
                color = Color(0xFFB3261E),
                fontSize = 12.sp
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onOpenAccessibility,
                modifier = Modifier.weight(1f)
            ) {
                androidx.compose.material3.Icon(
                    Icons.Rounded.AccessibilityNew,
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text("Accessibility")
            }
            OutlinedButton(
                onClick = onOpenOverlayPermission,
                modifier = Modifier.weight(1f),
                enabled = !accessStatus.overlayGranted
            ) {
                Text("Overlay")
            }
        }

        Text(
            "Panduan TECNO/HiOS: Settings → Accessibility → Downloaded apps → Kirin Clicker Auto Tap → hidupkan dan sahkan Allow. Jika servis kerap terhenti, semak Phone Master → Auto-start management dan tetapan Battery/Power saving; benarkan aplikasi berjalan di latar belakang. Nama menu mungkin berbeza mengikut versi HiOS.",
            color = Color.Gray,
            fontSize = 11.sp
        )

        Text(
            "Kirin Clicker tidak boleh meluluskan atau memintas Privacy/Accessibility secara automatik. Pengesahan itu mesti dibuat sendiri melalui tetapan sistem Android.",
            color = Color.Gray,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
