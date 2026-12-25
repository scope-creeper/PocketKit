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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pocketkit.app.logic.EverydayEngines
import com.pocketkit.app.ui.components.SectionCard
import com.pocketkit.app.ui.components.ToolScaffold
import com.pocketkit.app.ui.components.copyToClipboard

@Composable
fun TextCounterScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    val stats = remember(text) { EverydayEngines.analyzeText(text) }

    ToolScaffold(
        title = "Text & Word Counter",
        onBack = onBack,
        actions = {
            IconButton(onClick = { copyToClipboard(context, "Text", text) }) {
                Icon(imageVector = Icons.Default.ContentCopy, contentDescription = "Copy text")
            }
            IconButton(onClick = { text = "" }) {
                Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Clear")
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
            SectionCard(title = "Input Text") {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Paste or type text here…") },
                    minLines = 5,
                    maxLines = 10,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { text = text.uppercase() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("UPPER") }
                    OutlinedButton(
                        onClick = { text = text.lowercase() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("lower") }
                    OutlinedButton(
                        onClick = {
                            text = text.lowercase().replace(Regex("\\b\\w")) { it.value.uppercase() }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Title") }
                }
            }

            SectionCard(title = "Statistics") {
                StatLine("Words", stats.words.toString())
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                StatLine("Characters", stats.characters.toString())
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                StatLine("Characters (no spaces)", stats.charactersNoSpaces.toString())
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                StatLine("Sentences", stats.sentences.toString())
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                StatLine("Paragraphs", stats.paragraphs.toString())
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                val readTime = if (stats.readingTimeSeconds < 60) {
                    "${stats.readingTimeSeconds} sec"
                } else {
                    "${stats.readingTimeSeconds / 60} min ${stats.readingTimeSeconds % 60} sec"
                }
                StatLine("Est. Reading Time", readTime)
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
    }
}
