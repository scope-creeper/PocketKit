package com.pocketkit.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.pocketkit.app.logic.EncodingEngine
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold
import com.pocketkit.app.ui.components.copyToClipboard

@Composable
fun HexBinaryTextScreen(onBack: () -> Unit) {
    val initial = remember { EncodingEngine.fromText("Hello!") }
    var textValue by remember { mutableStateOf(initial.text) }
    var hexValue by remember { mutableStateOf(initial.hex) }
    var binaryValue by remember { mutableStateOf(initial.binary) }
    var decimalValue by remember { mutableStateOf(initial.decimal) }
    var base64Value by remember { mutableStateOf(initial.base64) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    fun applyResult(result: Result<com.pocketkit.app.logic.EncodedRepresentations>, skipField: String) {
        result.onSuccess { rep ->
            errorMsg = null
            if (skipField != "text") textValue = rep.text
            if (skipField != "hex") hexValue = rep.hex
            if (skipField != "binary") binaryValue = rep.binary
            if (skipField != "decimal") decimalValue = rep.decimal
            if (skipField != "base64") base64Value = rep.base64
        }.onFailure { err ->
            errorMsg = err.message
        }
    }

    ToolScaffold(
        title = "Hex · Binary · Text",
        onBack = onBack,
        actions = {
            IconButton(onClick = {
                textValue = ""
                hexValue = ""
                binaryValue = ""
                decimalValue = ""
                base64Value = ""
                errorMsg = null
            }) {
                Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Clear all")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (errorMsg != null) {
                Text(
                    text = errorMsg!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            EncodingFieldCard(
                label = "Text (UTF-8 Words)",
                value = textValue,
                monospace = false,
                onValueChange = {
                    textValue = it
                    val rep = EncodingEngine.fromText(it)
                    hexValue = rep.hex
                    binaryValue = rep.binary
                    decimalValue = rep.decimal
                    base64Value = rep.base64
                    errorMsg = null
                }
            )

            EncodingFieldCard(
                label = "Hexadecimal",
                value = hexValue,
                monospace = true,
                onValueChange = {
                    hexValue = it
                    applyResult(EncodingEngine.fromHex(it), skipField = "hex")
                }
            )

            EncodingFieldCard(
                label = "Binary (8-bit)",
                value = binaryValue,
                monospace = true,
                onValueChange = {
                    binaryValue = it
                    applyResult(EncodingEngine.fromBinary(it), skipField = "binary")
                }
            )

            EncodingFieldCard(
                label = "Decimal Bytes (0–255)",
                value = decimalValue,
                monospace = true,
                onValueChange = {
                    decimalValue = it
                    applyResult(EncodingEngine.fromDecimal(it), skipField = "decimal")
                }
            )

            EncodingFieldCard(
                label = "Base64",
                value = base64Value,
                monospace = true,
                onValueChange = {
                    base64Value = it
                    applyResult(EncodingEngine.fromBase64(it), skipField = "base64")
                }
            )
        }
    }
}

@Composable
private fun EncodingFieldCard(
    label: String,
    value: String,
    monospace: Boolean,
    onValueChange: (String) -> Unit
) {
    val context = LocalContext.current
    SectionCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            IconButton(onClick = { copyToClipboard(context, label, value) }) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy $label")
            }
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 5,
            shape = RoundedCornerShape(12.dp),
            textStyle = TextStyle(
                fontFamily = if (monospace) FontFamily.Monospace else FontFamily.SansSerif
            )
        )
    }
}
