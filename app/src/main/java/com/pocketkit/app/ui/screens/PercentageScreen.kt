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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pocketkit.app.logic.EverydayEngines
import com.pocketkit.app.logic.UnitConverterEngine
import com.pocketkit.app.ui.components.CopyableValueRow
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold

@Composable
fun PercentageScreen(onBack: () -> Unit) {
    var pctA by remember { mutableStateOf("20") }
    var baseB by remember { mutableStateOf("150") }

    var origPrice by remember { mutableStateOf("89.99") }
    var discPct by remember { mutableStateOf("25") }

    var changeFrom by remember { mutableStateOf("120") }
    var changeTo by remember { mutableStateOf("156") }

    ToolScaffold(title = "Percentage & Discount", onBack = onBack) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SectionCard(title = "Discount Calculator") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = origPrice,
                        onValueChange = { origPrice = it },
                        label = { Text("Price") },
                        prefix = { Text("$") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = discPct,
                        onValueChange = { discPct = it },
                        label = { Text("Discount %") },
                        suffix = { Text("%") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                val p = origPrice.toDoubleOrNull()
                val d = discPct.toDoubleOrNull()
                if (p != null && d != null) {
                    val (finalPrice, savings) = EverydayEngines.discountPrice(p, d)
                    CopyableValueRow("Final Price", String.format("$%.2f (Save $%.2f)", finalPrice, savings))
                }
            }

            SectionCard(title = "What is X% of Y?") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = pctA,
                        onValueChange = { pctA = it },
                        label = { Text("X (%)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = baseB,
                        onValueChange = { baseB = it },
                        label = { Text("Y (Base)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                val x = pctA.toDoubleOrNull()
                val y = baseB.toDoubleOrNull()
                if (x != null && y != null) {
                    val res = EverydayEngines.percentOf(x, y)
                    CopyableValueRow("Result", UnitConverterEngine.formatNumber(res))
                }
            }

            SectionCard(title = "Percentage Change (From → To)") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = changeFrom,
                        onValueChange = { changeFrom = it },
                        label = { Text("From") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = changeTo,
                        onValueChange = { changeTo = it },
                        label = { Text("To") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                val f = changeFrom.toDoubleOrNull()
                val t = changeTo.toDoubleOrNull()
                val delta = if (f != null && t != null) EverydayEngines.percentChange(f, t) else null
                if (delta != null) {
                    val sign = if (delta >= 0) "+" else ""
                    CopyableValueRow("Change", String.format("%s%.2f%%", sign, delta))
                }
            }
        }
    }
}
