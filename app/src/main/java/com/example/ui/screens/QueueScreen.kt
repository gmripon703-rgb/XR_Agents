package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.agents.TaskStatus
import com.example.data.AgentTaskEntity
import com.example.ui.MultiAgentUiState
import com.example.ui.QueueFilter
import com.example.ui.components.EmptyWorkspaceCard
import com.example.ui.components.TaskCard
import com.example.ui.theme.XrCyan

@Composable
fun QueueScreen(
    uiState: MultiAgentUiState,
    filter: QueueFilter,
    onFilterChange: (QueueFilter) -> Unit,
    onUpdateStatus: (AgentTaskEntity, TaskStatus) -> Unit,
    onDeleteTask: (AgentTaskEntity) -> Unit,
    onClearFinished: () -> Unit,
    onOpenDispatchDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredTasks = remember(uiState.tasks, filter) {
        when (filter) {
            QueueFilter.ALL -> uiState.tasks
            QueueFilter.PENDING -> uiState.tasks.filter { it.status == TaskStatus.NEEDS_APPROVAL.name }
            QueueFilter.ACTIVE -> uiState.tasks.filter {
                it.status == TaskStatus.QUEUED.name || it.status == TaskStatus.APPROVED.name
            }
            QueueFilter.DONE -> uiState.tasks.filter {
                it.status == TaskStatus.COMPLETED.name || it.status == TaskStatus.REJECTED.name
            }
        }
    }

    val hasFinished = remember(uiState.tasks) {
        uiState.tasks.any {
            it.status == TaskStatus.COMPLETED.name || it.status == TaskStatus.REJECTED.name
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QueueFilter.entries.forEach { item ->
                    FilterChip(
                        selected = filter == item,
                        onClick = { onFilterChange(item) },
                        label = { Text(item.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("queue_filter_${item.name.lowercase()}")
                    )
                }
            }
            if (hasFinished) {
                TextButton(
                    onClick = onClearFinished,
                    modifier = Modifier.testTag("queue_clear_finished")
                ) {
                    Text("Clear done")
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (filteredTasks.isEmpty()) {
                item {
                    EmptyWorkspaceCard(
                        icon = Icons.Rounded.Inbox,
                        title = "No tasks in ${filter.label}",
                        message = "Dispatch a command to Admin, SEO Search, POS, Multimedia, or Vio to populate this queue.",
                        accent = XrCyan,
                        actionLabel = "Dispatch Task",
                        onAction = onOpenDispatchDialog
                    )
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onApprove = { onUpdateStatus(task, TaskStatus.APPROVED) },
                        onReject = { onUpdateStatus(task, TaskStatus.REJECTED) },
                        onComplete = { onUpdateStatus(task, TaskStatus.COMPLETED) },
                        onDelete = { onDeleteTask(task) }
                    )
                }
            }
        }
    }
}
