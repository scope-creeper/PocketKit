package com.pocketkit.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.logic.ColorEngine
import com.pocketkit.app.logic.RgbColor
import com.pocketkit.app.ui.components.CopyableValueRow
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold
import kotlin.random.Random

@Composable
fun ColorPreviewerScreen(onBack: () -> Unit) {
    var red by remember { mutableIntStateOf(37) }
    var green by remember { mutableIntStateOf(99) }
    var blue by remember { mutableIntStateOf(235) }
    var hexInput by remember { mutableStateOf("#2563EB") }
    var hexError by remember { mutableStateOf(false) }

    val rgb = RgbColor(red, green, blue)
    val hexString = ColorEngine.toHex(rgb)
    val hsl = ColorEngine.rgbToHsl(rgb)
    val previewColor = Color(red, green, blue)
    val whiteContrast = ColorEngine.contrastRatio(rgb, RgbColor(255, 255, 255))
    val blackContrast = ColorEngine.contrastRatio(rgb, RgbColor(0, 0, 0))
    val onPreviewColor = if (whiteContrast >= blackContrast) Color.White else Color.Black

    fun updateFromSliders(r: Int, g: Int, b: Int) {
        red = r
        green = g
        blue = b
        hexInput = ColorEngine.toHex(RgbColor(r, g, b))
        hexError = false
    }

    ToolScaffold(
        title = "Color Previewer",
        onBack = onBack,
        actions = {
            IconButton(onClick = {
                updateFromSliders(Random.nextInt(256), Random.nextInt(256), Random.nextInt(256))
            }) {
                Icon(imageVector = Icons.Default.Shuffle, contentDescription = "Random color")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(previewColor)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = hexString,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold
                        ),
                        color = onPreviewColor
                    )
                    Text(
                        text = "rgb($red, $green, $blue)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = onPreviewColor.copy(alpha = 0.85f)
                    )
                }
            }

            SectionCard(title = "HEX & RGB Controls") {
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { text ->
                        hexInput = text
                        val parsed = ColorEngine.parseHex(text)
                        if (parsed != null) {
                            red = parsed.r
                            green = parsed.g
                            blue = parsed.b
                            hexError = false
                        } else {
                            hexError = text.isNotBlank()
                        }
                    },
                    label = { Text("HEX Code (e.g. #2563EB or #F0A)") },
                    isError = hexError,
                    supportingText = if (hexError) {
                        { Text("Enter a 3 or 6 digit hex color") }
                    } else null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                RgbSliderRow("Red", red, Color(0xFFEF4444)) { updateFromSliders(it, green, blue) }
                RgbSliderRow("Green", green, Color(0xFF22C55E)) { updateFromSliders(red, it, blue) }
                RgbSliderRow("Blue", blue, Color(0xFF3B82F6)) { updateFromSliders(red, green, it) }
            }

            SectionCard(title = "Color Values") {
                CopyableValueRow("HEX", hexString, monospace = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                CopyableValueRow("RGB", "rgb($red, $green, $blue)", monospace = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                CopyableValueRow("HSL", ColorEngine.formatHsl(hsl), monospace = true)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                CopyableValueRow("Android Compose", "Color(0xFF${hexString.removePrefix("#")})", monospace = true)
            }

            SectionCard(title = "WCAG Contrast Check") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("On White (#FFFFFF)")
                    Text(
                        text = String.format("%.2f:1 (%s)", whiteContrast, wcagRating(whiteContrast)),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("On Black (#000000)")
                    Text(
                        text = String.format("%.2f:1 (%s)", blackContrast, wcagRating(blackContrast)),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun RgbSliderRow(
    label: String,
    value: Int,
    color: Color,
    onValueChange: (Int) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text(
                value.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold)
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.toInt()) },
            valueRange = 0f..255f,
            colors = SliderDefaults.colors(thumbColor = color, activeTrackColor = color)
        )
    }
}

private fun wcagRating(ratio: Double): String = when {
    ratio >= 7.0 -> "AAA"
    ratio >= 4.5 -> "AA"
    ratio >= 3.0 -> "AA Large"
    else -> "Fail"
}
