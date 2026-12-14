package com.kirin.clicker.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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
import com.kirin.clicker.feature.settings.SettingsScreen

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private lateinit var accessStatusState: MutableState<ClickerAccessibilityStatus>
    private lateinit var darkThemeState: MutableState<Boolean>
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
        val prefs = getSharedPreferences(PREFERENCES_NAME, MODE_PRIVATE)
        accessStatusState = mutableStateOf(ClickerAccessibilityStatusReader.read(this))
        darkThemeState = mutableStateOf(prefs.getBoolean(KEY_DARK_THEME, false))

        setContent {
            val darkTheme by darkThemeState
            KirinTheme(darkTheme = darkTheme) {
                var selectedPage by remember { mutableIntStateOf(0) }
                val accessStatus by accessStatusState

                BackHandler(enabled = selectedPage != AUTO_CLICKER_PAGE) {
                    selectedPage = AUTO_CLICKER_PAGE
                }

                Scaffold(
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text("Kirin Clicker", fontWeight = FontWeight.Bold)
                                    Text(
                                        when (selectedPage) {
                                            0 -> "Auto Clicker"
                                            1 -> "Clicker Game"
                                            else -> "Settings"
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            actions = {
                                IconButton(onClick = { selectedPage = SETTINGS_PAGE }) {
                                    Icon(
                                        Icons.Rounded.Settings,
                                        contentDescription = "Open settings"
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
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        when (selectedPage) {
                            AUTO_CLICKER_PAGE -> {
                                KirinHeroCard(
                                    eyebrow = "AUTO CLICKER",
                                    title = "Automate your taps",
                                    description = "Choose a tap speed and target, then control it from the floating panel."
                                )
                                AutoClickerScreen(
                                    prefs = prefs,
                                    accessStatus = accessStatus,
                                    onRefreshAccessStatus = ::refreshAccessibilityStatus,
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
                            }

                            CLICKER_GAME_PAGE -> {
                                KirinHeroCard(
                                    eyebrow = "CLICKER GAME",
                                    title = "Grow your score",
                                    description = "Collect coins, buy power upgrades and keep your progress on this device."
                                )
                                ClickerGameScreen(prefs = prefs)
                            }

                            else -> {
                                SettingsScreen(
                                    versionName = BuildConfig.VERSION_NAME,
                                    darkTheme = darkTheme,
                                    onDarkThemeChanged = { enabled ->
                                        darkThemeState.value = enabled
                                        prefs.edit().putBoolean(KEY_DARK_THEME, enabled).apply()
                                    }
                                )
                            }
                        }
                    }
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
        const val PREFERENCES_NAME = "kirin_clicker"
        const val KEY_DARK_THEME = "dark_theme"
        const val AUTO_CLICKER_PAGE = 0
        const val CLICKER_GAME_PAGE = 1
        const val SETTINGS_PAGE = 2
        const val STATUS_REFRESH_INTERVAL_MS = 1_000L
        const val MAX_STATUS_REFRESH_ATTEMPTS = 5
    }
}