package com.pocketkit.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.pocketkit.app.logic.UnitCategory
import com.pocketkit.app.logic.UnitConverterEngine
import com.pocketkit.app.ui.components.CopyableValueRow
import com.pocketkit.app.ui.components.DropdownSelector
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold

@Composable
fun UnitConverterScreen(onBack: () -> Unit) {
    var selectedCategory by remember { mutableStateOf(UnitCategory.LENGTH) }
    val units = remember(selectedCategory) {
        UnitConverterEngine.unitsByCategory[selectedCategory].orEmpty()
    }
    var fromUnit by remember(selectedCategory) { mutableStateOf(units.first()) }
    var toUnit by remember(selectedCategory) { mutableStateOf(units.getOrElse(2) { units.last() }) }
    var inputText by remember { mutableStateOf("1") }

    val numericInput = inputText.toDoubleOrNull()
    val convertedValue = remember(numericInput, fromUnit, toUnit) {
        numericInput?.let { UnitConverterEngine.convert(it, fromUnit, toUnit) }
    }

    ToolScaffold(title = "Unit Converter", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(UnitCategory.entries) { category ->
                    FilterChip(
                        selected = category == selectedCategory,
                        onClick = { selectedCategory = category },
                        label = { Text(category.label) }
                    )
                }
            }

            SectionCard(title = "Convert") {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    label = { Text("Value (${fromUnit.symbol})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DropdownSelector(
                        label = "From",
                        items = units,
                        selectedItem = fromUnit,
                        itemLabel = { "${it.name} (${it.symbol})" },
                        onSelect = { fromUnit = it },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val tmp = fromUnit
                            fromUnit = toUnit
                            toUnit = tmp
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Swap units",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownSelector(
                        label = "To",
                        items = units,
                        selectedItem = toUnit,
                        itemLabel = { "${it.name} (${it.symbol})" },
                        onSelect = { toUnit = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider()

                val formatted = convertedValue?.let {
                    "${UnitConverterEngine.formatNumber(it)} ${toUnit.symbol}"
                } ?: "Enter a valid number"

                CopyableValueRow(
                    label = "Result",
                    value = formatted
                )
            }

            if (numericInput != null) {
                SectionCard(title = "All ${selectedCategory.label} Equivalents") {
                    units.forEachIndexed { index, unit ->
                        val v = UnitConverterEngine.convert(numericInput, fromUnit, unit)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = unit.name,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${UnitConverterEngine.formatNumber(v)} ${unit.symbol}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                        if (index < units.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}
