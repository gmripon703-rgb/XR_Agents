package com.example.ui.screens.workspaces

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.QueryStats
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.SeoNoteEntity
import com.example.ui.components.EmptyWorkspaceCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.XrEmerald

@Composable
fun SeoWorkspace(
    notes: List<SeoNoteEntity>,
    onAddNote: (clusterTitle: String, queryDraft: String, serpNote: String, routeForApproval: Boolean) -> Unit,
    onDeleteNote: (SeoNoteEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var clusterTitle by remember { mutableStateOf("") }
    var queryDraft by remember { mutableStateOf("") }
    var serpNote by remember { mutableStateOf("") }
    var routeForApproval by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
                        text = "New Keyword Cluster",
                        style = MaterialTheme.typography.titleMedium,
                        color = XrEmerald
                    )
                    OutlinedTextField(
                        value = clusterTitle,
                        onValueChange = {
                            clusterTitle = it
                            errorMessage = null
                        },
                        label = { Text("Cluster title") },
                        placeholder = { Text("e.g. XR Headset Accessories") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seo_cluster_input")
                    )
                    OutlinedTextField(
                        value = queryDraft,
                        onValueChange = {
                            queryDraft = it
                            errorMessage = null
                        },
                        label = { Text("Target query draft") },
                        placeholder = { Text("e.g. best wireless xr controller strap 2026") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seo_query_input")
                    )
                    OutlinedTextField(
                        value = serpNote,
                        onValueChange = { serpNote = it },
                        label = { Text("SERP notes") },
                        placeholder = { Text("Competitor gaps, FAQ snippets, intent notes") },
                        maxLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seo_serp_input")
                    )
                    if (errorMessage != null) {
                        Text(
                            text = errorMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { routeForApproval = !routeForApproval },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Route to Admin approval gate",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Switch(
                            checked = routeForApproval,
                            onCheckedChange = { routeForApproval = it }
                        )
                    }
                    com.example.ui.components.GradientGraphicButton(
                        text = "Save Cluster Draft",
                        colors = listOf(XrEmerald, com.example.ui.theme.XrTeal),
                        onClick = {
                            if (clusterTitle.isBlank() || queryDraft.isBlank()) {
                                errorMessage = "Enter both a cluster title and target query draft."
                            } else {
                                onAddNote(clusterTitle, queryDraft, serpNote, routeForApproval)
                                clusterTitle = ""
                                queryDraft = ""
                                serpNote = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("seo_save_button")
                    )
                }
            }
        }

        item {
            SectionHeader(title = "SAVED CLUSTERS (${notes.size})")
        }

        if (notes.isEmpty()) {
            item {
                EmptyWorkspaceCard(
                    icon = Icons.Rounded.QueryStats,
                    title = "No SEO drafts yet",
                    message = "Capture keyword clusters and SERP observations above to track and route them for approval.",
                    accent = XrEmerald
                )
            }
        } else {
            items(notes, key = { it.id }) { note ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = note.clusterTitle,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            if (note.linkedTaskId != null) {
                                StatusPill(text = "ROUTED", accent = XrEmerald)
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Text(
                                text = formatTimestamp(note.createdAt),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            IconButton(onClick = { onDeleteNote(note) }) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Delete SEO cluster",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Text(
                            text = note.queryDraft,
                            style = MaterialTheme.typography.labelMedium,
                            color = XrEmerald
                        )
                        if (note.serpNote.isNotBlank()) {
                            Text(
                                text = note.serpNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
