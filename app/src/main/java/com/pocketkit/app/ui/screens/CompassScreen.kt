package com.pocketkit.app.ui.screens

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pocketkit.app.logic.SensorMathEngine
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

@Composable
fun CompassScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var azimuth by remember { mutableFloatStateOf(0f) }
    var magneticFieldMicroTesla by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val rotationSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (rotationSensor == null && (accelSensor == null || magSensor == null)) {
            sensorAvailable = false
            onDispose { }
        } else {
            val accelReading = FloatArray(3)
            val magReading = FloatArray(3)
            var hasAccel = false
            var hasMag = false
            val rotationMatrix = FloatArray(9)
            val orientation = FloatArray(3)

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val deg = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
                            azimuth = smoothAngle(azimuth, deg)
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, accelReading, 0, 3)
                            hasAccel = true
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, magReading, 0, 3)
                            hasMag = true
                            val x = event.values[0]
                            val y = event.values[1]
                            val z = event.values[2]
                            magneticFieldMicroTesla = sqrt(x * x + y * y + z * z)
                        }
                    }

                    if (rotationSensor == null && hasAccel && hasMag) {
                        if (SensorManager.getRotationMatrix(rotationMatrix, null, accelReading, magReading)) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val deg = ((Math.toDegrees(orientation[0].toDouble()).toFloat()) + 360f) % 360f
                            azimuth = smoothAngle(azimuth, deg)
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            if (rotationSensor != null) {
                sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
            }
            if (magSensor != null) {
                sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
            }

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val cardinal = SensorMathEngine.azimuthToCardinal(azimuth)
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurface = MaterialTheme.colorScheme.onSurface
    val outline = MaterialTheme.colorScheme.outline

    ToolScaffold(title = "Compass", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (!sensorAvailable) {
                SectionCard {
                    Text(
                        text = "No magnetometer or rotation sensor found on this device.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${azimuth.roundToInt()}° $cardinal",
                        style = MaterialTheme.typography.headlineLarge.copy(fontSize = 40.sp),
                        color = onSurface
                    )
                    Text(
                        text = "Magnetic Heading",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Box(
                    modifier = Modifier.size(280.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width / 2f
                        val cy = size.height / 2f
                        val radius = size.minDimension / 2f - 16f

                        // Fixed top indicator triangle
                        val marker = Path().apply {
                            moveTo(cx, cy - radius - 12f)
                            lineTo(cx - 10f, cy - radius - 26f)
                            lineTo(cx + 10f, cy - radius - 26f)
                            close()
                        }
                        drawPath(marker, color = Color(0xFFDC2626))

                        // Rotating dial
                        rotate(degrees = -azimuth, pivot = Offset(cx, cy)) {
                            drawCircle(
                                color = outline,
                                radius = radius,
                                center = Offset(cx, cy),
                                style = Stroke(width = 3f)
                            )

                            for (deg in 0 until 360 step 5) {
                                val rad = (deg - 90) * PI / 180.0
                                val isMajor = deg % 90 == 0
                                val isMed = deg % 30 == 0
                                val tickLen = when {
                                    isMajor -> 22f
                                    isMed -> 14f
                                    else -> 7f
                                }
                                val start = Offset(
                                    x = cx + (radius - tickLen) * cos(rad).toFloat(),
                                    y = cy + (radius - tickLen) * sin(rad).toFloat()
                                )
                                val end = Offset(
                                    x = cx + radius * cos(rad).toFloat(),
                                    y = cy + radius * sin(rad).toFloat()
                                )
                                drawLine(
                                    color = if (deg == 0) Color(0xFFDC2626) else onSurface.copy(alpha = if (isMajor) 0.9f else 0.45f),
                                    start = start,
                                    end = end,
                                    strokeWidth = if (isMajor) 4f else 2f,
                                    cap = StrokeCap.Round
                                )
                            }

                            // North needle (red)
                            val northPath = Path().apply {
                                moveTo(cx, cy - radius * 0.68f)
                                lineTo(cx - 14f, cy)
                                lineTo(cx + 14f, cy)
                                close()
                            }
                            drawPath(northPath, color = Color(0xFFDC2626))

                            // South needle (muted)
                            val southPath = Path().apply {
                                moveTo(cx, cy + radius * 0.68f)
                                lineTo(cx - 14f, cy)
                                lineTo(cx + 14f, cy)
                                close()
                            }
                            drawPath(southPath, color = primaryColor.copy(alpha = 0.4f))

                            drawCircle(color = onSurface, radius = 8f, center = Offset(cx, cy))
                        }
                    }

                    Text(
                        text = "N",
                        color = Color(0xFFDC2626),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 42.dp)
                    )
                }

                SectionCard(title = "Sensor Status") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Magnetic Field")
                        Text(
                            text = String.format("%.1f µT", magneticFieldMicroTesla),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    val fieldNote = when {
                        magneticFieldMicroTesla == 0f -> "Hold device flat away from metal"
                        magneticFieldMicroTesla in 25f..65f -> "Normal Earth magnetic field"
                        else -> "Magnetic interference detected — move away from magnets/metal"
                    }
                    Text(
                        text = fieldNote,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun smoothAngle(current: Float, target: Float, alpha: Float = 0.2f): Float {
    var delta = target - current
    while (delta > 180f) delta -= 360f
    while (delta < -180f) delta += 360f
    return ((current + delta * alpha) + 360f) % 360f
}
