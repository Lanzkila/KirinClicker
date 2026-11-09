package com.kirin.clicker

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Purple = Color(0xFF6750A4)
private val Background = Color(0xFFF7F5FB)
private val Dark = Color(0xFF211B2B)

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("kirin_clicker", MODE_PRIVATE)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(
                primary = Purple,
                secondary = Color(0xFF625B71),
                background = Background,
                surface = Color.White
            )) {
                var page by remember { mutableIntStateOf(0) }
                var score by remember { mutableLongStateOf(prefs.getLong("score", 0L)) }
                var power by remember { mutableIntStateOf(prefs.getInt("power", 1)) }
                var interval by remember { mutableIntStateOf(prefs.getInt("interval", 500)) }
                var settingsOpen by remember { mutableStateOf(false) }

                LaunchedEffect(score, power, interval) {
                    prefs.edit().putLong("score", score).putInt("power", power)
                        .putInt("interval", interval).apply()
                }

                Scaffold(
                    containerColor = Background,
                    topBar = {
                        TopAppBar(
                            title = {
                                Column {
                                    Text("Kirin Clicker", fontWeight = FontWeight.Bold)
                                    Text("Tap smarter. Play faster.", fontSize = 12.sp, color = Color.Gray)
                                }
                            },
                            actions = {
                                IconButton(onClick = { settingsOpen = true }) {
                                    Icon(Icons.Rounded.Settings, contentDescription = "Settings")
                                }
                            }
                        )
                    },
                    bottomBar = {
                        NavigationBar(containerColor = Color.White) {
                            NavigationBarItem(
                                selected = page == 0,
                                onClick = { page = 0 },
                                icon = { Icon(Icons.Rounded.TouchApp, null) },
                                label = { Text("Auto") }
                            )
                            NavigationBarItem(
                                selected = page == 1,
                                onClick = { page = 1 },
                                icon = { Icon(Icons.Rounded.SportsEsports, null) },
                                label = { Text("Game") }
                            )
                        }
                    }
                ) { padding ->
                    Column(
                        Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Dark),
                            shape = RoundedCornerShape(26.dp)
                        ) {
                            Column(Modifier.fillMaxWidth().padding(22.dp)) {
                                Text(if (page == 0) "AUTO CLICKER" else "CLICKER GAME",
                                    color = Color(0xFFD0BCFF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text(if (page == 0) "Automate your taps" else "Grow your score",
                                    color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    if (page == 0) "Choose a tap speed, then control it from the floating panel."
                                    else "Tap to earn coins, improve your power and level up.",
                                    color = Color(0xFFE4DFEA), fontSize = 13.sp
                                )
                            }
                        }

                        if (page == 0) {
                            Panel("Tap interval", "Delay between automatic taps") {
                                Text("$interval ms", color = Purple, fontSize = 30.sp, fontWeight = FontWeight.Bold)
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
                            Panel("Auto tap setup", "Android requires explicit Accessibility permission") {
                                Button(
                                    onClick = {
                                        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.AccessibilityNew, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Open Accessibility settings")
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (!Settings.canDrawOverlays(this@MainActivity)) {
                                            startActivity(Intent(
                                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                Uri.parse("package:$packageName")
                                            ))
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Allow floating control") }
                                Text(
                                    "After enabling Kirin Clicker in Accessibility and allowing overlays, its floating panel appears. Start and stop tapping from that panel.",
                                    color = Color.Gray, fontSize = 12.sp
                                )
                            }
                        } else {
                            Panel("Your coins", "Saved automatically on this device") {
                                Text("%,d".format(score), fontSize = 36.sp, color = Purple, fontWeight = FontWeight.ExtraBold)
                                Text("Tap power: +$power coins", color = Color.Gray, fontSize = 13.sp)
                                LinearProgressIndicator(
                                    progress = { (score % 100L).toFloat() / 100f },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text("Level ${(score / 100L + 1L)}", fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = { score += power },
                                modifier = Modifier.fillMaxWidth().height(150.dp),
                                shape = RoundedCornerShape(26.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Rounded.TouchApp, null, modifier = Modifier.size(38.dp))
                                    Spacer(Modifier.height(8.dp))
                                    Text("TAP!", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                                    Text("+$power coins")
                                }
                            }
                            val upgradeCost = power * 50L
                            Panel("Power upgrade", "Increase the number of coins earned per tap") {
                                Text("Next upgrade: $upgradeCost coins")
                                Button(
                                    onClick = {
                                        score -= upgradeCost
                                        power += 1
                                    },
                                    enabled = score >= upgradeCost,
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Upgrade tap power") }
                                OutlinedButton(
                                    onClick = { score = 0L; power = 1 },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Rounded.RestartAlt, null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Reset game")
                                }
                            }
                        }
                    }
                }

                if (settingsOpen) {
                    AlertDialog(
                        onDismissRequest = { settingsOpen = false },
                        title = { Text("Kirin Clicker settings") },
                        text = { Text("Version 1.0.0\nModern Material 3\nAuto Clicker + Clicker Game") },
                        confirmButton = {
                            TextButton(onClick = { settingsOpen = false }) { Text("Done") }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun Panel(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
            content()
        }
    }
}
