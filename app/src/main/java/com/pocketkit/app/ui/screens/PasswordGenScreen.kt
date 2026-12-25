package com.pocketkit.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.pocketkit.app.logic.EverydayEngines
import com.pocketkit.app.ui.components.CopyableValueRow
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold

@Composable
fun PasswordGenScreen(onBack: () -> Unit) {
    var length by remember { mutableIntStateOf(16) }
    var useUpper by remember { mutableStateOf(true) }
    var useLower by remember { mutableStateOf(true) }
    var useDigits by remember { mutableStateOf(true) }
    var useSymbols by remember { mutableStateOf(true) }
    var seed by remember { mutableIntStateOf(0) }

    val (password, entropy) = remember(length, useUpper, useLower, useDigits, useSymbols, seed) {
        EverydayEngines.generatePassword(length, useUpper, useLower, useDigits, useSymbols)
    }

    val (strengthLabel, strengthColor, strengthProgress) = when {
        entropy >= 90 -> Triple("Very Strong", Color(0xFF16A34A), 1.0f)
        entropy >= 65 -> Triple("Strong", Color(0xFF2563EB), 0.75f)
        entropy >= 45 -> Triple("Moderate", Color(0xFFD97706), 0.5f)
        else -> Triple("Weak", Color(0xFFDC2626), 0.25f)
    }

    ToolScaffold(title = "Password Generator", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(title = "Generated Password") {
                CopyableValueRow("Password", password, monospace = true)
                LinearProgressIndicator(
                    progress = { strengthProgress },
                    modifier = Modifier.fillMaxWidth(),
                    color = strengthColor
                )
                Text(
                    text = "$strengthLabel · ${entropy.toInt()} bits of entropy",
                    style = MaterialTheme.typography.bodyMedium,
                    color = strengthColor
                )
                Button(
                    onClick = { seed++ },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                    Text("Generate New Password")
                }
            }

            SectionCard(title = "Options") {
                Text("Length: $length characters", style = MaterialTheme.typography.titleMedium)
                Slider(
                    value = length.toFloat(),
                    onValueChange = { length = it.toInt() },
                    valueRange = 8f..48f
                )
                OptionToggle("Uppercase (A–Z)", useUpper) { useUpper = it }
                OptionToggle("Lowercase (a–z)", useLower) { useLower = it }
                OptionToggle("Numbers (2–9)", useDigits) { useDigits = it }
                OptionToggle("Symbols (!@#\$…)", useSymbols) { useSymbols = it }
            }
        }
    }
}

@Composable
private fun OptionToggle(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
