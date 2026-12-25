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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AssistChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.pocketkit.app.logic.CurrencyEngine
import com.pocketkit.app.logic.CurrencyRatesState
import com.pocketkit.app.ui.components.CopyableValueRow
import com.pocketkit.app.ui.components.DropdownSelector
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold
import kotlinx.coroutines.launch

@Composable
fun CurrencyScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var ratesState by remember {
        mutableStateOf(
            CurrencyRatesState(
                ratesUsdBase = CurrencyEngine.fallbackRatesUsd,
                sourceLabel = "Fetching live rates…",
                isLive = false
            )
        )
    }
    var fromCurrency by remember { mutableStateOf(CurrencyEngine.currencies[0]) } // USD
    var toCurrency by remember { mutableStateOf(CurrencyEngine.currencies[3]) } // NZD
    var amountText by remember { mutableStateOf("100") }

    fun refreshRates() {
        scope.launch {
            ratesState = ratesState.copy(sourceLabel = "Updating live rates…")
            ratesState = CurrencyEngine.fetchLiveRates()
        }
    }

    LaunchedEffect(Unit) {
        ratesState = CurrencyEngine.fetchLiveRates()
    }

    val amount = amountText.toDoubleOrNull()
    val converted = amount?.let {
        CurrencyEngine.convert(it, fromCurrency.code, toCurrency.code, ratesState.ratesUsdBase)
    }
    val unitRate = CurrencyEngine.convert(1.0, fromCurrency.code, toCurrency.code, ratesState.ratesUsdBase)

    ToolScaffold(
        title = "Currency Converter",
        onBack = onBack,
        actions = {
            IconButton(onClick = { refreshRates() }) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh rates")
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
            AssistChip(
                onClick = { refreshRates() },
                label = { Text(ratesState.sourceLabel) }
            )

            SectionCard(title = "Exchange") {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount (${fromCurrency.code})") },
                    prefix = { Text("${fromCurrency.symbol} ") },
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
                        items = CurrencyEngine.currencies,
                        selectedItem = fromCurrency,
                        itemLabel = { "${it.code} · ${it.name}" },
                        onSelect = { fromCurrency = it },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = {
                            val tmp = fromCurrency
                            fromCurrency = toCurrency
                            toCurrency = tmp
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Swap currencies",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    DropdownSelector(
                        label = "To",
                        items = CurrencyEngine.currencies,
                        selectedItem = toCurrency,
                        itemLabel = { "${it.code} · ${it.name}" },
                        onSelect = { toCurrency = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider()

                val resultText = converted?.let {
                    String.format("%s%.2f %s", toCurrency.symbol, it, toCurrency.code)
                } ?: "Enter a valid amount"

                CopyableValueRow(label = "Converted", value = resultText)

                Text(
                    text = String.format("1 %s = %.4f %s", fromCurrency.code, unitRate, toCurrency.code),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (amount != null) {
                SectionCard(title = "Quick Reference (${fromCurrency.symbol}$amountText ${fromCurrency.code})") {
                    val quickCodes = listOf("USD", "EUR", "GBP", "NZD", "AUD", "CAD", "JPY", "INR")
                    quickCodes.filter { it != fromCurrency.code }.forEachIndexed { idx, code ->
                        val info = CurrencyEngine.currencies.first { it.code == code }
                        val value = CurrencyEngine.convert(amount, fromCurrency.code, code, ratesState.ratesUsdBase)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${info.code} (${info.name})", style = MaterialTheme.typography.bodyMedium)
                            Text(
                                String.format("%s%.2f", info.symbol, value),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                            )
                        }
                        if (idx < quickCodes.size - 2) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
    }
}
