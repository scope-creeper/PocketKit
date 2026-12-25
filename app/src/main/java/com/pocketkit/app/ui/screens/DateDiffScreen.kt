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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateDiffScreen(onBack: () -> Unit) {
    val formatter = remember { DateTimeFormatter.ofPattern("EEE, MMM d, yyyy") }
    var startDate by remember { mutableStateOf(LocalDate.now()) }
    var endDate by remember { mutableStateOf(LocalDate.now().plusDays(30)) }
    var includeEndDate by remember { mutableStateOf(false) }

    var pickingStart by remember { mutableStateOf(false) }
    var pickingEnd by remember { mutableStateOf(false) }

    var offsetDaysText by remember { mutableStateOf("45") }

    val diff = remember(startDate, endDate, includeEndDate) {
        DateTimeEngine.calculateDateDiff(startDate, endDate, includeEndDate)
    }

    if (pickingStart || pickingEnd) {
        val initialMillis = (if (pickingStart) startDate else endDate)
            .atStartOfDay(ZoneOffset.UTC)
            .toInstant()
            .toEpochMilli()
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = {
                pickingStart = false
                pickingEnd = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val picked = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                            if (pickingStart) startDate = picked else endDate = picked
                        }
                        pickingStart = false
                        pickingEnd = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = {
                    pickingStart = false
                    pickingEnd = false
                }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    ToolScaffold(title = "Days Between Dates", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(title = "Select Dates") {
                DatePickerRow(
                    label = "Start Date",
                    formattedDate = startDate.format(formatter),
                    onClick = { pickingStart = true }
                )
                DatePickerRow(
                    label = "End Date",
                    formattedDate = endDate.format(formatter),
                    onClick = { pickingEnd = true }
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Include end date (+1 day)", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = includeEndDate, onCheckedChange = { includeEndDate = it })
                }
            }

            SectionCard(title = "Difference") {
                CopyableValueRow(
                    label = "Total Days",
                    value = "${diff.totalDays} days"
                )
                HorizontalDivider()
                SummaryStatRow("Weeks & Days", "${diff.weeks} wk, ${diff.remainingDays} d")
                SummaryStatRow("Calendar Span", "${diff.years}y ${diff.months}m ${diff.days}d")
                SummaryStatRow("Weekdays (Mon–Fri)", "${diff.weekdays} days")
                SummaryStatRow("Weekend Days", "${diff.weekends} days")
                SummaryStatRow("Total Hours", "${diff.totalDays * 24} hrs")
            }

            SectionCard(title = "Add / Subtract Days from Start Date") {
                OutlinedTextField(
                    value = offsetDaysText,
                    onValueChange = { offsetDaysText = it },
                    label = { Text("Days offset (use - for past)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                val offset = offsetDaysText.toLongOrNull()
                if (offset != null) {
                    val target = startDate.plusDays(offset)
                    CopyableValueRow(
                        label = if (offset >= 0) "+$offset days" else "$offset days",
                        value = target.format(formatter)
                    )
                }
            }
        }
    }
}

@Composable
private fun DatePickerRow(
    label: String,
    formattedDate: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedButton(onClick = onClick, shape = RoundedCornerShape(12.dp)) {
            Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text(formattedDate)
        }
    }
}

@Composable
private fun SummaryStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
    }
}
