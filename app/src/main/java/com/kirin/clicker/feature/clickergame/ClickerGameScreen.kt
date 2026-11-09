package com.kirin.clicker.feature.clickergame

import android.content.SharedPreferences
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import com.kirin.clicker.core.ui.KirinPanel

@Composable
fun ClickerGameScreen(prefs: SharedPreferences) {
    var score by remember { mutableLongStateOf(prefs.getLong("score", 0L)) }
    var power by remember { mutableIntStateOf(prefs.getInt("power", 1)) }

    LaunchedEffect(score, power) {
        prefs.edit().putLong("score", score).putInt("power", power).apply()
    }

    KirinPanel("Your coins", "Saved automatically on this device") {
        Text("%,d".format(score), fontSize = 36.sp, color = Color(0xFF6750A4), fontWeight = FontWeight.ExtraBold)
        Text("Tap power: +$power coins", color = Color.Gray, fontSize = 13.sp)
        LinearProgressIndicator(
            progress = { (score % 100L).toFloat() / 100f },
            modifier = Modifier.fillMaxWidth()
        )
        Text("Level ${score / 100L + 1L}", fontWeight = FontWeight.SemiBold)
    }

    Button(
        onClick = { score += power },
        modifier = Modifier.fillMaxWidth().height(150.dp),
        shape = RoundedCornerShape(26.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Rounded.TouchApp, contentDescription = null, modifier = Modifier.height(38.dp))
            Spacer(Modifier.height(8.dp))
            Text("TAP!", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            Text("+$power coins")
        }
    }

    val upgradeCost = power * 50L
    KirinPanel("Power upgrade", "Increase the number of coins earned per tap") {
        Text("Next upgrade: $upgradeCost coins")
        Button(
            onClick = { score -= upgradeCost; power += 1 },
            enabled = score >= upgradeCost,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Upgrade tap power") }
        OutlinedButton(
            onClick = { score = 0L; power = 1 },
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.RestartAlt, contentDescription = null)
            Spacer(Modifier.height(0.dp))
            Text("Reset game")
        }
    }
}
