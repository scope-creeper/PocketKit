package com.pocketkit.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pocketkit.app.logic.DateTimeEngine
import com.pocketkit.app.ui.components.CopyableValueRow
import com.pocketkit.app.ui.components.DropdownSelector
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun TimeConverterScreen(onBack: () -> Unit) {
    val defaultZone = remember {
        val sys = ZoneId.systemDefault().id
        if (sys in DateTimeEngine.popularZones) sys else DateTimeEngine.popularZones.first()
    }
    var fromZone by remember { mutableStateOf(defaultZone) }
    var toZone by remember { mutableStateOf(if (defaultZone == "UTC") "America/New_York" else "UTC") }
    var hour by remember { mutableIntStateOf(LocalTime.now().hour) }
    var minute by remember { mutableIntStateOf(LocalTime.now().minute) }

    var liveEpoch by remember { mutableLongStateOf(Instant.now().epochSecond) }
    var epochInput by remember { mutableStateOf(Instant.now().epochSecond.toString()) }

    LaunchedEffect(Unit) {
        while (true) {
            liveEpoch = Instant.now().epochSecond
            delay(1000)
        }
    }

    val sourceDateTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(hour, minute))
    val converted = DateTimeEngine.convertTimeZone(sourceDateTime, fromZone, toZone)
    val timeFmt = remember { DateTimeFormatter.ofPattern("EEE, MMM d · HH:mm (hh:mm a) z") }

    ToolScaffold(title = "Time Converter", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(title = "Time Zone Converter") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DropdownSelector(
                        label = "From Zone",
                        items = DateTimeEngine.popularZones,
                        selectedItem = fromZone,
                        itemLabel = { it.replace("_", " ") },
                        onSelect = { fromZone = it },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val tmp = fromZone
                            fromZone = toZone
                            toZone = tmp
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Swap zones",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownSelector(
                        label = "To Zone",
                        items = DateTimeEngine.popularZones,
                        selectedItem = toZone,
                        itemLabel = { it.replace("_", " ") },
                        onSelect = { toZone = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format("Selected Time: %02d:%02d", hour, minute),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Button(
                        onClick = {
                            val now = LocalTime.now(ZoneId.of(fromZone))
                            hour = now.hour
                            minute = now.minute
                        },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Now")
                    }
                }

                Text("Hour: $hour", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = hour.toFloat(),
                    onValueChange = { hour = it.toInt() },
                    valueRange = 0f..23f,
                    steps = 22
                )

                Text("Minute: $minute", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = minute.toFloat(),
                    onValueChange = { minute = it.toInt() },
                    valueRange = 0f..59f
                )

                HorizontalDivider()

                CopyableValueRow(
                    label = "Converted (${toZone.replace("_", " ")})",
                    value = converted.format(timeFmt)
                )
            }

            SectionCard(title = "Unix Epoch Timestamp") {
                CopyableValueRow(
                    label = "Current Unix Time (seconds)",
                    value = liveEpoch.toString(),
                    monospace = true
                )

                OutlinedTextField(
                    value = epochInput,
                    onValueChange = { epochInput = it },
                    label = { Text("Epoch seconds to convert") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                val parsedEpoch = epochInput.trim().toLongOrNull()
                if (parsedEpoch != null) {
                    val normalizedSeconds = if (parsedEpoch > 9_999_999_999L) parsedEpoch / 1000 else parsedEpoch
                    CopyableValueRow(
                        label = "UTC",
                        value = DateTimeEngine.epochSecondsToFormatted(normalizedSeconds, "UTC"),
                        monospace = true
                    )
                    CopyableValueRow(
                        label = "Target Zone (${toZone.replace("_", " ")})",
                        value = DateTimeEngine.epochSecondsToFormatted(normalizedSeconds, toZone),
                        monospace = true
                    )
                }
            }

            SectionCard(title = "World Clock Snapshot") {
                val nowInstant = Instant.ofEpochSecond(liveEpoch)
                val shortFmt = DateTimeFormatter.ofPattern("HH:mm:ss · EEE")
                listOf("Pacific/Auckland", "Asia/Tokyo", "Europe/London", "UTC", "America/New_York", "America/Los_Angeles")
                    .forEachIndexed { idx, zone ->
                        val formatted = nowInstant.atZone(ZoneId.of(zone)).format(shortFmt)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(zone.substringAfter("/").replace("_", " "), style = MaterialTheme.typography.bodyMedium)
                            Text(formatted, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                        }
                        if (idx < 5) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
            }
        }
    }
}
