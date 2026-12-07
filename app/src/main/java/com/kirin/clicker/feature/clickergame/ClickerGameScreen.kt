package com.kirin.clicker.feature.clickergame

import android.content.SharedPreferences
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kirin.clicker.core.ui.KirinPanel

@Composable
fun ClickerGameScreen(prefs: SharedPreferences) {
    var gameState by remember {
        mutableStateOf(
            ClickerGameState.fromStored(
                coins = prefs.getLong(KEY_COINS, 0L),
                tapPower = prefs.getInt(KEY_TAP_POWER, 1)
            )
        )
    }
    var showResetConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(gameState) {
        prefs.edit()
            .putLong(KEY_COINS, gameState.coins)
            .putInt(KEY_TAP_POWER, gameState.tapPower)
            .apply()
    }

    KirinPanel("Your coins", "Progress is saved automatically on this device") {
        Text(
            "%,d".format(gameState.coins),
            fontSize = 36.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.ExtraBold
        )
        androidx.compose.foundation.layout.Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "Tap power: +\${gameState.tapPower}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text("Level \${gameState.level}", fontWeight = FontWeight.SemiBold)
        }
        LinearProgressIndicator(
            progress = { gameState.levelProgress },
            modifier = Modifier.fillMaxWidth()
        )
        if (!gameState.canTap) {
            Text(
                "Coin limit reached. Further taps are disabled to protect saved progress.",
                color = MaterialTheme.colorScheme.error,
                fontSize = 12.sp
            )
        }
    }

    Button(
        onClick = {
            gameState = gameState.tap() ?: gameState
        },
        enabled = gameState.canTap,
        modifier = Modifier.fillMaxWidth().height(150.dp),
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Rounded.TouchApp,
                contentDescription = null,
                modifier = Modifier.height(38.dp)
            )
            Text("TAP!", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text("+\${gameState.tapPower} coins")
        }
    }

    KirinPanel("Power upgrade", "Spend coins to increase the reward from every tap") {
        Text("Next upgrade: %,d coins".format(gameState.upgradeCost))
        Button(
            onClick = {
                gameState = gameState.upgrade() ?: gameState
            },
            enabled = gameState.canUpgrade,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                if (gameState.tapPower == Int.MAX_VALUE) {
                    "Maximum power reached"
                } else {
                    "Upgrade tap power"
                }
            )
        }
        OutlinedButton(
            onClick = { showResetConfirmation = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null)
            Text("Reset game")
        }
    }

    if (showResetConfirmation) {
        AlertDialog(
            onDismissRequest = { showResetConfirmation = false },
            title = { Text("Reset game progress?") },
            text = {
                Text("This resets your coins and tap power to their starting values. This action cannot be undone.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        gameState = ClickerGameState()
                        showResetConfirmation = false
                    }
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmation = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

private const val KEY_COINS = "score"
private const val KEY_TAP_POWER = "power"