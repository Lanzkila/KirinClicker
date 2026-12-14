package com.kirin.clicker.feature.autoclicker

import android.content.SharedPreferences
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kirin.clicker.app.accessibility.ClickerAccessibilityStatus
import com.kirin.clicker.core.automation.AutoClickerPreferenceKeys
import com.kirin.clicker.core.automation.TapPosition
import com.kirin.clicker.core.ui.KirinPanel

@Composable
fun AutoClickerScreen(
    prefs: SharedPreferences,
    accessStatus: ClickerAccessibilityStatus,
    onRefreshAccessStatus: () -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenOverlayPermission: () -> Unit
) {
    var interval by remember {
        mutableIntStateOf(
            prefs.getInt(AutoClickerPreferenceKeys.INTERVAL_MS, 500)
                .coerceIn(100, 3000)
        )
    }
    var tapPosition by remember {
        mutableStateOf(
            TapPosition.fromStorageKey(
                prefs.getString(AutoClickerPreferenceKeys.TAP_POSITION, null)
            )
        )
    }
    var showAccessibilityDisclosure by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(interval) {
        prefs.edit().putInt(AutoClickerPreferenceKeys.INTERVAL_MS, interval).apply()
    }
    LaunchedEffect(tapPosition) {
        prefs.edit()
            .putString(AutoClickerPreferenceKeys.TAP_POSITION, tapPosition.storageKey)
            .apply()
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
            "Accessibility dan overlay telah dikesan. Floating control tersedia apabila servis menerima event sistem."
    }

    val statusColor = when {
        accessStatus.isReady -> Color(0xFF2E7D32)
        accessStatus.isEnabled && accessStatus.isConnected -> Color(0xFFB26A00)
        else -> MaterialTheme.colorScheme.error
    }

    val serviceErrorMessage = when (accessStatus.lastServiceError) {
        "SERVICE_NOT_CONNECTED" ->
            "Servis belum menerima sambungan aktif daripada Android."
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
        "GESTURE_CANCELLED" ->
            "Android membatalkan gesture. Auto tap dihentikan untuk mengelakkan loop yang tidak menghasilkan tap."
        else -> null
    }

    KirinPanel("Tap interval", "Delay between automatic taps") {
        Text(
            "$interval ms",
            color = MaterialTheme.colorScheme.primary,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold
        )
        Slider(
            value = interval.toFloat(),
            onValueChange = { interval = it.toInt().coerceIn(100, 3000) },
            valueRange = 100f..3000f
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Fast · 100 ms", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
            Text("Slow · 3000 ms", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp)
        }
    }

    KirinPanel("Tap position", "Pilih lokasi tap yang akan digunakan pada paparan semasa") {
        val rows = listOf(
            listOf(TapPosition.TOP_LEFT, TapPosition.TOP_CENTER, TapPosition.TOP_RIGHT),
            listOf(TapPosition.CENTER_LEFT, TapPosition.CENTER, TapPosition.CENTER_RIGHT),
            listOf(TapPosition.BOTTOM_LEFT, TapPosition.BOTTOM_CENTER, TapPosition.BOTTOM_RIGHT)
        )
        rows.forEach { rowPositions ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowPositions.forEach { position ->
                    val selected = tapPosition == position
                    OutlinedButton(
                        onClick = { tapPosition = position },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 3.dp, vertical = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            contentColor = if (selected) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSurface
                            }
                        )
                    ) {
                        Text(position.label, fontSize = 10.sp)
                    }
                }
            }
        }
        Text(
            "Selected: " + tapPosition.label + ". Kedudukan dikira semula mengikut resolusi dan orientasi semasa.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
    }

    KirinPanel("Accessibility connection", "Semakan servis, privacy access dan floating permission") {
        Text(
            statusTitle,
            color = statusColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(statusDescription, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Text(
            "Kirin Clicker uses Accessibility to send taps only after you press Start. " +
                "The service receives window-change events to manage its floating panel; " +
                "it does not read screen text or window content.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp
        )
        TextButton(onClick = onRefreshAccessStatus) {
            Text("Refresh connection status")
        }

        if (serviceErrorMessage != null) {
            Text(
                serviceErrorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp
            )
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { showAccessibilityDisclosure = true },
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

        TextButton(onClick = { showAccessibilityDisclosure = true }) {
            Text("Review Accessibility explanation")
        }

        Text(
            "Panduan TECNO/HiOS: Settings → Accessibility → Downloaded apps → Kirin Clicker Auto Tap → hidupkan dan sahkan Allow. Jika servis kerap terhenti, semak Phone Master → Auto-start management dan tetapan Battery/Power saving; benarkan aplikasi berjalan di latar belakang. Nama menu mungkin berbeza mengikut versi HiOS.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp
        )

        Text(
            "Kirin Clicker tidak boleh meluluskan atau memintas Privacy/Accessibility secara automatik. Pengesahan itu mesti dibuat sendiri melalui tetapan sistem Android.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium
        )
    }

    if (showAccessibilityDisclosure) {
        AlertDialog(
            onDismissRequest = { showAccessibilityDisclosure = false },
            title = {
                Text("Accessibility permission: disclosure and consent")
            },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 360.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Why it is needed", fontWeight = FontWeight.Bold)
                    Text(
                        "Kirin Clicker uses Android AccessibilityService to perform repeated " +
                            "tap gestures at the position and interval you select. Tapping " +
                            "Start in the floating control is required before any repeated taps begin."
                    )
                    Text("Information accessed", fontWeight = FontWeight.Bold)
                    Text(
                        "Android sends window-change events to this service. An event may " +
                            "include the package identifier of the app currently in front. " +
                            "Kirin Clicker uses this only to manage the floating control. " +
                            "The service cannot retrieve window content and does not read " +
                            "screen text, passwords, or the content of other apps."
                    )
                    Text("Use and sharing", fontWeight = FontWeight.Bold)
                    Text(
                        "These service events are processed on this device and are not " +
                            "sent to Kirin Clicker servers. Your tap interval and selected " +
                            "tap position are stored locally in app preferences."
                    )
                    Text("What the taps can do", fontWeight = FontWeight.Bold)
                    Text(
                        "While running, the service sends taps to the selected position " +
                            "in the currently visible app. A tap may activate any button " +
                            "or control at that location. Stop Auto Clicker before opening " +
                            "sensitive screens or whenever you no longer need it."
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showAccessibilityDisclosure = false
                        onOpenAccessibility()
                    }
                ) {
                    Text("Agree and continue")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAccessibilityDisclosure = false }) {
                    Text("Do not agree")
                }
            }
        )
    }
}