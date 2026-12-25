package com.pocketkit.app.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.pocketkit.app.logic.SensorMathEngine
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

@SuppressLint("MissingPermission")
@Composable
fun DecibelMeterScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    var isListening by remember { mutableStateOf(true) }
    var currentDb by remember { mutableDoubleStateOf(0.0) }
    var minDb by remember { mutableDoubleStateOf(Double.MAX_VALUE) }
    var maxDb by remember { mutableDoubleStateOf(0.0) }
    var sumDb by remember { mutableDoubleStateOf(0.0) }
    var sampleCount by remember { mutableIntStateOf(0) }
    val history = remember { mutableStateListOf<Float>() }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun resetStats() {
        minDb = Double.MAX_VALUE
        maxDb = 0.0
        sumDb = 0.0
        sampleCount = 0
        history.clear()
    }

    LaunchedEffect(hasPermission, isListening) {
        if (!hasPermission || !isListening) return@LaunchedEffect

        withContext(Dispatchers.IO) {
            val sampleRate = 44100
            val minBuf = AudioRecord.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            if (minBuf <= 0) {
                errorMsg = "Microphone audio configuration not supported on this device."
                return@withContext
            }

            val record = runCatching {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    minBuf * 2
                )
            }.getOrNull()

            if (record == null || record.state != AudioRecord.STATE_INITIALIZED) {
                errorMsg = "Could not initialize microphone."
                record?.release()
                return@withContext
            }

            val buffer = ShortArray(minBuf)
            errorMsg = null
            try {
                record.startRecording()
                while (isActive) {
                    val read = record.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        val db = SensorMathEngine.pcmSamplesToDecibels(buffer, read)
                        withContext(Dispatchers.Main) {
                            currentDb = currentDb * 0.65 + db * 0.35
                            if (currentDb > 0.5) {
                                if (currentDb < minDb) minDb = currentDb
                                if (currentDb > maxDb) maxDb = currentDb
                                sumDb += currentDb
                                sampleCount++
                            }
                            history.add(currentDb.toFloat())
                            if (history.size > 48) history.removeAt(0)
                        }
                    }
                }
            } finally {
                runCatching { record.stop() }
                record.release()
            }
        }
    }

    val gaugeColor = when {
        currentDb < 50 -> Color(0xFF16A34A)
        currentDb < 75 -> Color(0xFFD97706)
        else -> Color(0xFFDC2626)
    }

    ToolScaffold(title = "Decibel Meter", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (!hasPermission) {
                SectionCard(title = "Microphone Permission Needed") {
                    Text(
                        text = "Grant microphone access to measure live ambient sound levels in decibels (dB). Audio is processed locally in memory and never recorded or saved.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Mic, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                        Text("Allow Microphone")
                    }
                }
            } else {
                if (errorMsg != null) {
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error)
                }

                Box(
                    modifier = Modifier.size(220.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackColor = MaterialTheme.colorScheme.surfaceVariant
                    Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                        val stroke = Stroke(width = 22f, cap = StrokeCap.Round)
                        drawArc(
                            color = trackColor,
                            startAngle = 140f,
                            sweepAngle = 260f,
                            useCenter = false,
                            style = stroke
                        )
                        val sweep = ((currentDb / 110.0).coerceIn(0.0, 1.0) * 260.0).toFloat()
                        drawArc(
                            color = gaugeColor,
                            startAngle = 140f,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = stroke
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format("%.1f", currentDb),
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 44.sp),
                            color = gaugeColor
                        )
                        Text(
                            text = "dB SPL",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = SensorMathEngine.decibelDescription(currentDb),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                SectionCard(title = "Live Level History") {
                    val barColor = MaterialTheme.colorScheme.primary
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    ) {
                        val maxBars = 48
                        val gap = 4f
                        val barWidth = (size.width - gap * (maxBars - 1)) / maxBars
                        history.forEachIndexed { index, dbVal ->
                            val frac = (dbVal / 110f).coerceIn(0.04f, 1f)
                            val h = size.height * frac
                            drawRoundRect(
                                color = if (dbVal >= 75f) Color(0xFFDC2626) else barColor,
                                topLeft = Offset(index * (barWidth + gap), size.height - h),
                                size = Size(barWidth, h),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        }
                    }
                }

                SectionCard {
                    val avg = if (sampleCount > 0) sumDb / sampleCount else 0.0
                    val minVal = if (minDb == Double.MAX_VALUE) 0.0 else minDb
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        DbStat("MIN", minVal)
                        DbStat("AVG", avg)
                        DbStat("MAX", maxDb)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { isListening = !isListening },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text(if (isListening) "Pause" else "Resume")
                    }
                    OutlinedButton(
                        onClick = { resetStats() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 6.dp)
                        )
                        Text("Reset")
                    }
                }
            }
        }
    }
}

@Composable
private fun DbStat(label: String, value: Double) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = String.format("%.1f dB", value),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
        )
    }
}
