package com.example.ui.screens.workspaces

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.MediaQueueItemEntity
import com.example.ui.components.EmptyWorkspaceCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.XrCoral
import com.example.ui.theme.XrEmerald

private val TRANSCODE_SPECS = listOf(
    "H.265 1080p",
    "H.264 4K",
    "WebP Optimized",
    "AAC Audio"
)

@Composable
fun MultimediaWorkspace(
    items: List<MediaQueueItemEntity>,
    onAddMedia: (String, String, String, String, String) -> Unit,
    onCycleStatus: (MediaQueueItemEntity) -> Unit,
    onUpdatePreset: (MediaQueueItemEntity, String) -> Unit,
    onDeleteItem: (MediaQueueItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var presetChoice by remember { mutableStateOf(TRANSCODE_SPECS.first()) }
    var tagInput by remember { mutableStateOf("") }

    val picker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { pickedUri ->
        if (pickedUri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    pickedUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val name = queryMediaFileName(context, pickedUri)
            val mime = context.contentResolver.getType(pickedUri).orEmpty()
            onAddMedia(pickedUri.toString(), name, mime, presetChoice, tagInput)
            tagInput = ""
        }
    }

    val openPicker: () -> Unit = {
        picker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Media Queue",
                        style = MaterialTheme.typography.titleMedium,
                        color = XrCoral
                    )
                    Text(
                        text = "Attach photos or videos using Android Photo Picker with zero storage permissions.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TRANSCODE_SPECS.forEach { spec ->
                            FilterChip(
                                selected = presetChoice == spec,
                                onClick = { presetChoice = spec },
                                label = { Text(spec) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = XrCoral.copy(alpha = 0.2f),
                                    selectedLabelColor = XrCoral
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = tagInput,
                        onValueChange = { tagInput = it },
                        label = { Text("Asset tags (optional)") },
                        placeholder = { Text("promo, reel, hero") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("media_tags_input")
                    )
                    com.example.ui.components.GradientGraphicButton(
                        text = "Pick Image or Video",
                        icon = Icons.Rounded.AddPhotoAlternate,
                        colors = listOf(XrCoral, com.example.ui.theme.XrMagenta),
                        onClick = openPicker,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("media_picker_button")
                    )
                }
            }
        }

        item {
            SectionHeader(title = "QUEUED ASSETS (${items.size})")
        }

        if (items.isEmpty()) {
            item {
                EmptyWorkspaceCard(
                    icon = Icons.Rounded.PermMedia,
                    title = "No media queued",
                    message = "Select an image or video to configure its transcode preset and asset tags.",
                    accent = XrCoral,
                    actionLabel = "Pick Media",
                    onAction = openPicker
                )
            }
        } else {
            items(items, key = { it.id }) { entry ->
                MediaQueueRow(
                    entry = entry,
                    onCycleStatus = { onCycleStatus(entry) },
                    onRotatePreset = {
                        val next = (TRANSCODE_SPECS.indexOf(entry.preset) + 1) % TRANSCODE_SPECS.size
                        onUpdatePreset(entry, TRANSCODE_SPECS[next])
                    },
                    onDelete = { onDeleteItem(entry) }
                )
            }
        }
    }
}

@Composable
private fun MediaQueueRow(
    entry: MediaQueueItemEntity,
    onCycleStatus: () -> Unit,
    onRotatePreset: () -> Unit,
    onDelete: () -> Unit
) {
    val badgeColor = when (entry.status) {
        "READY" -> XrEmerald
        "ARCHIVED" -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> XrCoral
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PermMedia,
                    contentDescription = null,
                    tint = XrCoral.copy(alpha = 0.65f),
                    modifier = Modifier.size(24.dp)
                )
                AsyncImage(
                    model = Uri.parse(entry.uriString),
                    contentDescription = entry.displayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = entry.displayName,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(
                        text = entry.status,
                        accent = badgeColor,
                        modifier = Modifier.clickable(onClick = onCycleStatus)
                    )
                    StatusPill(
                        text = entry.preset,
                        accent = XrCoral,
                        modifier = Modifier.clickable(onClick = onRotatePreset)
                    )
                }
                if (entry.tags.isNotBlank()) {
                    Text(
                        text = entry.tags,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = "Delete queued asset",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun queryMediaFileName(context: Context, uri: Uri): String {
    val resolved = runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val col = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (col >= 0) cursor.getString(col) else null
            } else null
        }
    }.getOrNull()
    return resolved ?: uri.lastPathSegment ?: "Queued Media"
}
