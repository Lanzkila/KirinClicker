package com.kirin.clicker.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kirin.clicker.BuildConfig
import com.kirin.clicker.app.accessibility.ClickerAccessibilityStatus
import com.kirin.clicker.app.accessibility.ClickerAccessibilityStatusReader
import com.kirin.clicker.core.navigation.KirinBottomNavigation
import com.kirin.clicker.core.ui.KirinHeroCard
import com.kirin.clicker.core.ui.KirinTheme
import com.kirin.clicker.feature.autoclicker.AutoClickerScreen
import com.kirin.clicker.feature.clickergame.ClickerGameScreen

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private lateinit var accessStatusState: MutableState<ClickerAccessibilityStatus>
    private val statusHandler = Handler(Looper.getMainLooper())
    private var statusRefreshAttempts = 0

    private val statusRefreshRunnable = object : Runnable {
        override fun run() {
            if (!::accessStatusState.isInitialized) return

            refreshAccessibilityStatus()
            if (statusRefreshAttempts < MAX_STATUS_REFRESH_ATTEMPTS) {
                statusRefreshAttempts += 1
                statusHandler.postDelayed(this, STATUS_REFRESH_INTERVAL_MS)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("kirin_clicker", MODE_PRIVATE)
        accessStatusState = mutableStateOf(ClickerAccessibilityStatusReader.read(this))

        setContent {
            KirinTheme {
                var selectedPage by remember { mutableIntStateOf(0) }
                var settingsOpen by remember { mutableStateOf(false) }
                val accessStatus by accessStatusState

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text("Kirin Clicker", fontWeight = FontWeight.Bold)
                                    Text(
                                        "Tap smarter. Play faster.",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            },
                            actions = {
                                IconButton(onClick = { settingsOpen = true }) {
                                    Icon(
                                        Icons.Rounded.Settings,
                                        contentDescription = "Settings"
                                    )
                                }
                            }
                        )
                    },
                    bottomBar = {
                        KirinBottomNavigation(selectedIndex = selectedPage) {
                            selectedPage = it
                        }
                    }
                ) { padding ->
                    Column(
                        Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        KirinHeroCard(
                            eyebrow = if (selectedPage == 0) "AUTO CLICKER" else "CLICKER GAME",
                            title = if (selectedPage == 0) "Automate your taps" else "Grow your score",
                            description = if (selectedPage == 0) {
                                "Choose a tap speed, then control it from the floating panel."
                            } else {
                                "Tap to earn coins, improve your power and level up."
                            }
                        )

                        if (selectedPage == 0) {
                            AutoClickerScreen(
                                prefs = prefs,
                                accessStatus = accessStatus,
                                onRefreshAccessStatus = {
                                    refreshAccessibilityStatus()
                                },
                                onOpenAccessibility = {
                                    startActivity(
                                        Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                                    )
                                },
                                onOpenOverlayPermission = {
                                    if (!Settings.canDrawOverlays(this@MainActivity)) {
                                        startActivity(
                                            Intent(
                                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                Uri.parse("package:$packageName")
                                            )
                                        )
                                    }
                                }
                            )
                        } else {
                            ClickerGameScreen(prefs = prefs)
                        }
                    }
                }

                if (settingsOpen) {
                    AlertDialog(
                        onDismissRequest = { settingsOpen = false },
                        title = { Text("Kirin Clicker settings") },
                        text = {
                            Text(
                                "Version ${BuildConfig.VERSION_NAME}\n" +
                                    "Modern Material 3\n" +
                                    "Auto Clicker + Clicker Game"
                            )
                        },
                        confirmButton = {
                            TextButton(onClick = { settingsOpen = false }) {
                                Text("Done")
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::accessStatusState.isInitialized) {
            statusHandler.removeCallbacks(statusRefreshRunnable)
            statusRefreshAttempts = 0
            statusHandler.post(statusRefreshRunnable)
        }
    }

    override fun onPause() {
        statusHandler.removeCallbacks(statusRefreshRunnable)
        super.onPause()
    }

    override fun onDestroy() {
        statusHandler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun refreshAccessibilityStatus() {
        accessStatusState.value = ClickerAccessibilityStatusReader.read(this)
    }

    private companion object {
        const val STATUS_REFRESH_INTERVAL_MS = 1_000L
        const val MAX_STATUS_REFRESH_ATTEMPTS = 5
    }
}
