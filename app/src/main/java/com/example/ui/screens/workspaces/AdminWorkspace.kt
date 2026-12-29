package com.example.ui.screens.workspaces

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.agents.TaskStatus
import com.example.data.AgentTaskEntity
import com.example.ui.MultiAgentUiState
import com.example.ui.components.EmptyWorkspaceCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TaskCard
import com.example.ui.components.TelemetryStatTile
import com.example.ui.screens.CompactLogRow
import com.example.ui.theme.XrAmber
import com.example.ui.theme.XrCyan
import com.example.ui.theme.XrEmerald

@Composable
fun AdminWorkspace(
    uiState: MultiAgentUiState,
    onOpenDispatch: () -> Unit,
    onOpenExport: () -> Unit,
    onUpdateTaskStatus: (AgentTaskEntity, TaskStatus) -> Unit,
    onDeleteTask: (AgentTaskEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val approvals = remember(uiState.tasks) {
        uiState.tasks.filter { it.status == TaskStatus.NEEDS_APPROVAL.name }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TelemetryStatTile(
                    label = "APPROVALS",
                    value = approvals.size.toString(),
                    accent = XrAmber,
                    modifier = Modifier.weight(1f)
                )
                TelemetryStatTile(
                    label = "TOTAL TASKS",
                    value = uiState.tasks.size.toString(),
                    accent = XrCyan,
                    modifier = Modifier.weight(1f)
                )
                TelemetryStatTile(
                    label = "LOG ROWS",
                    value = uiState.logs.size.toString(),
                    accent = XrEmerald,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                com.example.ui.components.GradientGraphicButton(
                    text = "Route Task",
                    icon = Icons.Rounded.AddTask,
                    colors = listOf(XrCyan, com.example.ui.theme.XrRoyalBlue),
                    onClick = onOpenDispatch,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_dispatch_button")
                )
                com.example.ui.components.TintedActionButton(
                    text = "Export",
                    icon = Icons.Rounded.IosShare,
                    accent = XrEmerald,
                    onClick = onOpenExport,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_export_button")
                )
            }
        }

        item {
            SectionHeader(title = "PENDING APPROVAL GATES (${approvals.size})")
        }

        if (approvals.isEmpty()) {
            item {
                EmptyWorkspaceCard(
                    icon = Icons.Rounded.AdminPanelSettings,
                    title = "Approval gate is clear",
                    message = "Tasks flagged for Admin review from SEO Search, POS, or manual dispatch appear here.",
                    accent = XrCyan
                )
            }
        } else {
            items(approvals, key = { it.id }) { task ->
                TaskCard(
                    task = task,
                    onApprove = { onUpdateTaskStatus(task, TaskStatus.APPROVED) },
                    onReject = { onUpdateTaskStatus(task, TaskStatus.REJECTED) },
                    onComplete = { onUpdateTaskStatus(task, TaskStatus.COMPLETED) },
                    onDelete = { onDeleteTask(task) }
                )
            }
        }

        if (uiState.logs.isNotEmpty()) {
            item {
                SectionHeader(title = "RECENT DISPATCH ACTIVITY")
            }
            items(uiState.logs.take(6), key = { it.id }) { entry ->
                CompactLogRow(entry = entry)
            }
        }
    }
}
