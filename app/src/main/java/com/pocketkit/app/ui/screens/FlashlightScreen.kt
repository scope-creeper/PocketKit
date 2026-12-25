package com.pocketkit.app.ui.screens

import android.content.Context
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashlightOff
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold
import kotlinx.coroutines.delay

@Composable
fun FlashlightScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val cameraManager = remember { context.getSystemService(Context.CAMERA_SERVICE) as CameraManager }
    val flashCameraId = remember {
        runCatching {
            cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id)
                    .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    var isTorchOn by remember { mutableStateOf(false) }
    var isSosActive by remember { mutableStateOf(false) }
    var statusError by remember { mutableStateOf<String?>(null) }

    fun setTorch(enabled: Boolean) {
        val id = flashCameraId ?: return
        runCatching {
            cameraManager.setTorchMode(id, enabled)
            isTorchOn = enabled
            statusError = null
        }.onFailure {
            statusError = "Could not control flashlight: ${it.message}"
        }
    }

    LaunchedEffect(isSosActive) {
        if (!isSosActive || flashCameraId == null) return@LaunchedEffect
        // International Morse SOS: ... --- ...
        val patternMs = listOf(
            200L, 200L, 200L, 200L, 200L, 400L,
            600L, 200L, 600L, 200L, 600L, 400L,
            200L, 200L, 200L, 200L, 200L, 1200L
        )
        while (isSosActive) {
            for (i in patternMs.indices) {
                if (!isSosActive) break
                val on = i % 2 == 0
                setTorch(on)
                delay(patternMs[i])
            }
        }
        setTorch(false)
    }

    DisposableEffect(Unit) {
        onDispose {
            if (flashCameraId != null) {
                runCatching { cameraManager.setTorchMode(flashCameraId, false) }
            }
        }
    }

    ToolScaffold(title = "Flashlight", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterVertically)
        ) {
            if (flashCameraId == null) {
                SectionCard {
                    Text(
                        text = "No camera flash hardware detected on this device.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            } else {
                val activeColor = if (isTorchOn) Color(0xFFFACC15) else MaterialTheme.colorScheme.surfaceVariant
                val iconTint = if (isTorchOn) Color(0xFF1E293B) else MaterialTheme.colorScheme.onSurfaceVariant

                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(activeColor)
                        .clickable {
                            isSosActive = false
                            setTorch(!isTorchOn)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isTorchOn) Icons.Default.FlashlightOn else Icons.Default.FlashlightOff,
                        contentDescription = "Toggle Flashlight",
                        tint = iconTint,
                        modifier = Modifier.size(72.dp)
                    )
                }

                Text(
                    text = when {
                        isSosActive -> "SOS Beacon Active"
                        isTorchOn -> "Flashlight ON"
                        else -> "Tap to Turn On"
                    },
                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold)
                )

                Button(
                    onClick = {
                        isSosActive = !isSosActive
                        if (!isSosActive) setTorch(false)
                    },
                    modifier = Modifier.fillMaxWidth(0.7f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSosActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text(if (isSosActive) "Stop SOS" else "Start SOS Morse")
                }

                if (statusError != null) {
                    Text(statusError!!, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
