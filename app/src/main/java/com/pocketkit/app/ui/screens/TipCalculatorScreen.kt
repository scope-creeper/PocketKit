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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pocketkit.app.logic.EverydayEngines
import com.pocketkit.app.ui.components.CopyableValueRow
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold

@Composable
fun TipCalculatorScreen(onBack: () -> Unit) {
    var billText by remember { mutableStateOf("65.00") }
    var tipPercent by remember { mutableDoubleStateOf(15.0) }
    var splitCount by remember { mutableIntStateOf(2) }
    var roundUp by remember { mutableStateOf(false) }

    val bill = billText.toDoubleOrNull() ?: 0.0
    val result = EverydayEngines.calculateTip(bill, tipPercent, splitCount, roundUp)

    ToolScaffold(title = "Tip & Split Calculator", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(title = "Bill Details") {
                OutlinedTextField(
                    value = billText,
                    onValueChange = { billText = it },
                    label = { Text("Bill Amount") },
                    prefix = { Text("$") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Tip: ${tipPercent.toInt()}%", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 15, 18, 20, 25).forEach { pct ->
                        FilterChip(
                            selected = tipPercent.toInt() == pct,
                            onClick = { tipPercent = pct.toDouble() },
                            label = { Text("$pct%") }
                        )
                    }
                }
                Slider(
                    value = tipPercent.toFloat(),
                    onValueChange = { tipPercent = it.toInt().toDouble() },
                    valueRange = 0f..35f
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Split Between", style = MaterialTheme.typography.titleMedium)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (splitCount > 1) splitCount-- }) {
                            Icon(imageVector = Icons.Default.Remove, contentDescription = "Decrease people")
                        }
                        Text(
                            text = "$splitCount",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(onClick = { if (splitCount < 30) splitCount++ }) {
                            Icon(imageVector = Icons.Default.Add, contentDescription = "Increase people")
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Round up per person")
                    Switch(checked = roundUp, onCheckedChange = { roundUp = it })
                }
            }

            SectionCard(title = "Breakdown") {
                CopyableValueRow("Per Person", String.format("$%.2f", result.perPersonTotal))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Tip per person")
                    Text(String.format("$%.2f", result.perPersonTip), fontWeight = FontWeight.SemiBold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Tip")
                    Text(String.format("$%.2f", result.tipAmount), fontWeight = FontWeight.SemiBold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Grand Total")
                    Text(String.format("$%.2f", result.totalAmount), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
