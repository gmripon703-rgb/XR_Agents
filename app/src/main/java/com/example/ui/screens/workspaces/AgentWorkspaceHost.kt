package com.example.ui.screens.workspaces

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.XrPureWhite
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.agents.AgentRole
import com.example.agents.TaskStatus
import com.example.data.AgentTaskEntity
import com.example.data.MediaQueueItemEntity
import com.example.data.PosLineItemEntity
import com.example.data.SeoNoteEntity
import com.example.data.VioTriggerEntity
import com.example.ui.MultiAgentUiState
import com.example.ui.components.StatusPill

@Composable
fun AgentWorkspaceHost(
    role: AgentRole,
    uiState: MultiAgentUiState,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onToggleMode: (AgentRole) -> Unit,
    onOpenDispatch: (AgentRole) -> Unit,
    onUpdateTaskStatus: (AgentTaskEntity, TaskStatus) -> Unit,
    onDeleteTask: (AgentTaskEntity) -> Unit,
    onOpenExport: () -> Unit,
    onAddSeoNote: (String, String, String, Boolean) -> Unit,
    onDeleteSeoNote: (SeoNoteEntity) -> Unit,
    onAddPosItem: (String, String, Int, Long, Boolean) -> Unit,
    onUpdatePosQuantity: (PosLineItemEntity, Int) -> Unit,
    onDeletePosItem: (PosLineItemEntity) -> Unit,
    onClearPosRegister: () -> Unit,
    onSetTaxRate: (Double) -> Unit,
    onSendPosSummary: () -> Unit,
    onAddMediaItem: (String, String, String, String, String) -> Unit,
    onCycleMediaStatus: (MediaQueueItemEntity) -> Unit,
    onUpdateMediaPreset: (MediaQueueItemEntity, String) -> Unit,
    onDeleteMediaItem: (MediaQueueItemEntity) -> Unit,
    onAddVioTrigger: (String, AgentRole, String) -> Unit,
    onSetVioTriggerEnabled: (VioTriggerEntity, Boolean) -> Unit,
    onDeleteVioTrigger: (VioTriggerEntity) -> Unit,
    onProcessVoiceIntent: (String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isSilent = uiState.isSilent(role)

    Column(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            role.accentColor.copy(alpha = 0.25f),
                            MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.90f),
                            role.secondaryAccentColor.copy(alpha = 0.18f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(role.accentColor.copy(alpha = 0.65f), role.secondaryAccentColor.copy(alpha = 0.35f))
                    ),
                    shape = RoundedCornerShape(18.dp)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showBackButton) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("workspace_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to console",
                            tint = com.example.ui.theme.XrPureWhite
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(role.gradientColors)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = role.icon,
                        contentDescription = role.title,
                        tint = com.example.ui.theme.XrPureWhite,
                        modifier = Modifier.size(23.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = role.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = com.example.ui.theme.XrPureWhite
                        )
                        StatusPill(text = role.code, accent = role.accentColor)
                    }
                    Text(
                        text = if (isSilent) "Local / Silent" else "Active Lead",
                        style = MaterialTheme.typography.labelSmall,
                        color = com.example.ui.theme.XrPureWhite.copy(alpha = 0.78f)
                    )
                }
                Switch(
                    checked = !isSilent,
                    onCheckedChange = { onToggleMode(role) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = com.example.ui.theme.XrPureWhite,
                        checkedTrackColor = role.accentColor
                    ),
                    modifier = Modifier.testTag("workspace_mode_switch")
                )
                Spacer(modifier = Modifier.width(4.dp))
            }
        }

        when (role) {
            AgentRole.ADMIN -> AdminWorkspace(
                uiState = uiState,
                onOpenDispatch = { onOpenDispatch(AgentRole.ADMIN) },
                onOpenExport = onOpenExport,
                onUpdateTaskStatus = onUpdateTaskStatus,
                onDeleteTask = onDeleteTask
            )
            AgentRole.SEO_SEARCH -> SeoWorkspace(
                notes = uiState.seoNotes,
                onAddNote = onAddSeoNote,
                onDeleteNote = onDeleteSeoNote
            )
            AgentRole.POS -> PosWorkspace(
                uiState = uiState,
                onAddItem = onAddPosItem,
                onUpdateQuantity = onUpdatePosQuantity,
                onDeleteItem = onDeletePosItem,
                onClearRegister = onClearPosRegister,
                onSetTaxRate = onSetTaxRate,
                onSendSummary = onSendPosSummary,
                onNotify = onNotify
            )
            AgentRole.MULTIMEDIA -> MultimediaWorkspace(
                items = uiState.mediaQueue,
                onAddMedia = onAddMediaItem,
                onCycleStatus = onCycleMediaStatus,
                onUpdatePreset = onUpdateMediaPreset,
                onDeleteItem = onDeleteMediaItem
            )
            AgentRole.VIO -> VioWorkspace(
                triggers = uiState.vioTriggers,
                lastCapturedText = uiState.lastCapturedVoiceText,
                onAddTrigger = onAddVioTrigger,
                onSetEnabled = onSetVioTriggerEnabled,
                onDeleteTrigger = onDeleteVioTrigger,
                onProcessIntent = onProcessVoiceIntent,
                onNotify = onNotify
            )
        }
    }
}
