package com.pocketkit.app.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.sqrt

@Composable
fun BubbleLevelScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var pitchDeg by remember { mutableFloatStateOf(0f) }
    var rollDeg by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accel == null) {
            hasSensor = false
            onDispose { }
        } else {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val ax = event.values[0]
                    val ay = event.values[1]
                    val az = event.values[2]
                    val roll = Math.toDegrees(atan2(ax.toDouble(), sqrt((ay * ay + az * az).toDouble()))).toFloat()
                    val pitch = Math.toDegrees(atan2(ay.toDouble(), sqrt((ax * ax + az * az).toDouble()))).toFloat()
                    rollDeg = rollDeg * 0.8f + roll * 0.2f
                    pitchDeg = pitchDeg * 0.8f + pitch * 0.2f
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
            onDispose { sensorManager.unregisterListener(listener) }
        }
    }

    val isLevel = abs(rollDeg) < 1.2f && abs(pitchDeg) < 1.2f
    val accent = if (isLevel) Color(0xFF16A34A) else MaterialTheme.colorScheme.primary
    val outline = MaterialTheme.colorScheme.outline

    ToolScaffold(title = "Bubble Level", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (!hasSensor) {
                SectionCard {
                    Text("No accelerometer sensor detected on this device.")
                }
            } else {
                Text(
                    text = if (isLevel) "LEVEL" else "Tilt Device Flat",
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )

                Canvas(modifier = Modifier.size(260.dp)) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val radius = size.minDimension / 2f - 12f

                    drawCircle(color = outline, radius = radius, center = Offset(cx, cy), style = Stroke(width = 4f))
                    drawCircle(color = outline.copy(alpha = 0.5f), radius = radius * 0.5f, center = Offset(cx, cy), style = Stroke(width = 2f))
                    drawCircle(color = accent.copy(alpha = 0.7f), radius = 26f, center = Offset(cx, cy), style = Stroke(width = 3f))

                    drawLine(color = outline.copy(alpha = 0.4f), start = Offset(cx - radius, cy), end = Offset(cx + radius, cy), strokeWidth = 2f)
                    drawLine(color = outline.copy(alpha = 0.4f), start = Offset(cx, cy - radius), end = Offset(cx, cy + radius), strokeWidth = 2f)

                    val maxTilt = 45f
                    val dx = (-rollDeg / maxTilt).coerceIn(-1f, 1f) * (radius - 26f)
                    val dy = (pitchDeg / maxTilt).coerceIn(-1f, 1f) * (radius - 26f)

                    drawCircle(
                        color = accent,
                        radius = 22f,
                        center = Offset(cx + dx, cy + dy)
                    )
                }

                SectionCard(title = "Angles") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Roll (Left / Right)")
                        Text(String.format("%.1f°", rollDeg), fontWeight = FontWeight.SemiBold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Pitch (Front / Back)")
                        Text(String.format("%.1f°", pitchDeg), fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}
