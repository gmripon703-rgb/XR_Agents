package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ui.ExportFormat
import com.example.ui.MultiAgentUiState
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.XrCyan
import com.example.ui.theme.XrEmerald

@Composable
fun ExportScreen(
    uiState: MultiAgentUiState,
    format: ExportFormat,
    onFormatChange: (ExportFormat) -> Unit,
    buildReport: (MultiAgentUiState, ExportFormat) -> String,
    onLogExport: (ExportFormat) -> Unit,
    onClearLogs: () -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reportText = remember(uiState, format) { buildReport(uiState, format) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExportFormat.entries.forEach { item ->
                    FilterChip(
                        selected = format == item,
                        onClick = { onFormatChange(item) },
                        label = { Text(item.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("export_format_${item.name.lowercase()}")
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                StatusPill(text = "${uiState.logs.size} LOGS", accent = XrEmerald)
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "LIVE REPORT PREVIEW",
                            style = MaterialTheme.typography.labelMedium,
                            color = XrCyan
                        )
                        Text(
                            text = "${reportText.length} chars",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = reportText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontFamily = MaterialTheme.typography.labelMedium.fontFamily
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                com.example.ui.components.TintedActionButton(
                    text = "Copy",
                    icon = Icons.Rounded.ContentCopy,
                    accent = XrCyan,
                    onClick = {
                        copyTextToClipboard(context, "XR Multi-Agent Report", reportText)
                        onNotify("Report copied to clipboard")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_copy_button")
                )
                com.example.ui.components.GradientGraphicButton(
                    text = "Share",
                    icon = Icons.Rounded.Share,
                    colors = listOf(XrCyan, com.example.ui.theme.XrRoyalBlue, com.example.ui.theme.XrIndigo),
                    onClick = {
                        shareTextReport(context, "XR Multi-Agent Report", reportText)
                        onLogExport(format)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_share_button")
                )
            }
        }

        item {
            SectionHeader(
                title = "PERSISTED LOGS (agent_logs.json)",
                trailing = {
                    TextButton(
                        onClick = onClearLogs,
                        modifier = Modifier.testTag("export_clear_logs_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear")
                    }
                }
            )
            if (uiState.logFilePath.isNotBlank()) {
                Text(
                    text = uiState.logFilePath,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
        }

        items(uiState.logs, key = { it.id }) { entry ->
            CompactLogRow(entry = entry)
        }
    }
}

fun shareTextReport(context: Context, subject: String, content: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, content)
    }
    context.startActivity(Intent.createChooser(sendIntent, subject))
}

private fun copyTextToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
}
