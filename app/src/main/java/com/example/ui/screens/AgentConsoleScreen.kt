package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.agents.AgentLogEntry
import com.example.agents.AgentRegistry
import com.example.agents.AgentRole
import com.example.ui.MultiAgentUiState
import com.example.ui.components.ActiveRatioRing
import com.example.ui.components.GradientIconAction
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryStatTile
import com.example.ui.components.formatTimestamp
import com.example.ui.theme.XrAmber
import com.example.ui.theme.XrCyan
import com.example.ui.theme.XrEmerald
import com.example.ui.theme.XrPureWhite

@Composable
fun AgentConsoleScreen(
    uiState: MultiAgentUiState,
    selectedAgent: AgentRole?,
    onSelectAgent: (AgentRole) -> Unit,
    onToggleMode: (AgentRole) -> Unit,
    onQuickDispatch: (AgentRole, String) -> Unit,
    onOpenDispatchDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    var quickCommand by remember { mutableStateOf("") }
    var targetRole by remember { mutableStateOf(AgentRole.ADMIN) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            ConsoleHeroBanner(
                activeLeads = uiState.activeLeadCount,
                totalAgents = AgentRegistry.all.size,
                pendingApprovals = uiState.pendingApprovalCount,
                queuedTasks = uiState.queuedTaskCount
            )
        }

        item {
            QuickCommandBar(
                command = quickCommand,
                onCommandChange = { quickCommand = it },
                targetRole = targetRole,
                onCycleTarget = {
                    val entries = AgentRegistry.all
                    val nextIndex = (entries.indexOf(targetRole) + 1) % entries.size
                    targetRole = entries[nextIndex]
                },
                onSend = {
                    val text = quickCommand.trim()
                    if (text.isNotEmpty()) {
                        onQuickDispatch(targetRole, text)
                        quickCommand = ""
                    }
                }
            )
        }

        item {
            SectionHeader(
                title = "AGENT REGISTRY  ·  ${AgentRegistry.all.size} NODES",
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(AgentRegistry.all, key = { it.name }) { role ->
            val isSilent = uiState.isSilent(role)
            val taskCount = uiState.taskCountFor(role)
            AgentRosterCard(
                role = role,
                isSilent = isSilent,
                activeTaskCount = taskCount,
                isSelected = selectedAgent == role,
                onClick = { onSelectAgent(role) },
                onToggleMode = { onToggleMode(role) }
            )
        }

        if (uiState.logs.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "RECENT LOGS  ·  agent_logs.json",
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            items(uiState.logs.take(5), key = { it.id }) { entry ->
                CompactLogRow(entry = entry)
            }
        }
    }
}

@Composable
private fun ConsoleHeroBanner(
    activeLeads: Int,
    totalAgents: Int,
    pendingApprovals: Int,
    queuedTasks: Int
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_console_hero_1798567885524)
    } else {
        null
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(androidx.compose.foundation.layout.IntrinsicSize.Min)
            .clip(RoundedCornerShape(22.dp))
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    listOf(XrCyan.copy(alpha = 0.65f), XrEmerald.copy(alpha = 0.45f))
                ),
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        AsyncImage(
            model = R.drawable.img_console_hero_1798567885524,
            contentDescription = "XR Command Mesh Graphic",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xDD060A14),
                            Color(0xAA081020),
                            Color(0x33081020)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x22060A14),
                            Color(0xBB070B14)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(
                        text = "COMMAND ONLINE",
                        accent = XrEmerald,
                        leadingDot = true
                    )
                    Text(
                        text = "Multi-Agent Hub",
                        style = MaterialTheme.typography.headlineSmall,
                        color = XrPureWhite
                    )
                    Text(
                        text = "Coordinate routing, approvals, and local workflows.",
                        style = MaterialTheme.typography.bodySmall,
                        color = XrPureWhite.copy(alpha = 0.78f),
                        maxLines = 2
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                ActiveRatioRing(
                    activeCount = activeLeads,
                    totalCount = totalAgents
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TelemetryStatTile(
                    label = "ACTIVE",
                    value = activeLeads.toString(),
                    accent = XrEmerald,
                    translucent = true,
                    modifier = Modifier.weight(1f)
                )
                TelemetryStatTile(
                    label = "APPROVALS",
                    value = pendingApprovals.toString(),
                    accent = XrAmber,
                    translucent = true,
                    modifier = Modifier.weight(1f)
                )
                TelemetryStatTile(
                    label = "QUEUED",
                    value = queuedTasks.toString(),
                    accent = XrCyan,
                    translucent = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun QuickCommandBar(
    command: String,
    onCommandChange: (String) -> Unit,
    targetRole: AgentRole,
    onCycleTarget: () -> Unit,
    onSend: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        targetRole.accentColor.copy(alpha = 0.16f),
                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.90f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        targetRole.accentColor.copy(alpha = 0.55f),
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                ),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Terminal,
                        contentDescription = null,
                        tint = targetRole.accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "QUICK DISPATCH",
                        style = MaterialTheme.typography.labelMedium,
                        color = XrPureWhite.copy(alpha = 0.85f)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.linearGradient(targetRole.gradientColors))
                        .border(
                            1.dp,
                            XrPureWhite.copy(alpha = 0.35f),
                            RoundedCornerShape(50)
                        )
                        .clickable(onClick = onCycleTarget)
                        .testTag("quick_target_role_chip")
                        .padding(horizontal = 13.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "${targetRole.title} · ${targetRole.code}",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = XrPureWhite
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = command,
                    onValueChange = onCommandChange,
                    placeholder = {
                        Text(
                            text = targetRole.defaultQuickCommand,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = targetRole.accentColor,
                        unfocusedBorderColor = targetRole.accentColor.copy(alpha = 0.35f),
                        focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.55f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_command_input")
                )
                GradientIconAction(
                    icon = Icons.Rounded.Send,
                    contentDescription = "Send quick command",
                    colors = targetRole.gradientColors,
                    onClick = onSend,
                    enabled = command.isNotBlank(),
                    modifier = Modifier.testTag("quick_command_send")
                )
            }
        }
    }
}

@Composable
private fun AgentRosterCard(
    role: AgentRole,
    isSilent: Boolean,
    activeTaskCount: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggleMode: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    val modeColor = if (isSilent) MaterialTheme.colorScheme.onSurfaceVariant else XrEmerald
    val modeLabel = if (isSilent) "LOCAL / SILENT" else "ACTIVE LEAD"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isSelected) 12.dp else 4.dp,
                shape = shape,
                ambientColor = role.accentColor.copy(alpha = 0.35f),
                spotColor = role.secondaryAccentColor.copy(alpha = 0.35f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        role.accentColor.copy(alpha = if (isSelected) 0.28f else 0.17f),
                        MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.88f),
                        role.secondaryAccentColor.copy(alpha = if (isSelected) 0.22f else 0.12f)
                    )
                )
            )
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        role.accentColor.copy(alpha = if (isSelected) 0.9f else 0.55f),
                        role.secondaryAccentColor.copy(alpha = if (isSelected) 0.7f else 0.28f)
                    )
                ),
                shape = shape
            )
            .clickable(onClick = onClick)
            .testTag("agent_card_${role.name.lowercase()}")
    ) {
        // Subtle decorative corner graphic glow
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        role.accentColor.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.15f),
                    radius = size.height * 1.1f
                ),
                center = Offset(size.width * 0.92f, size.height * 0.15f),
                radius = size.height * 1.1f
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Bold vibrant gradient icon squircle
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(15.dp),
                            ambientColor = role.accentColor.copy(alpha = 0.6f),
                            spotColor = role.secondaryAccentColor.copy(alpha = 0.6f)
                        )
                        .clip(RoundedCornerShape(15.dp))
                        .background(Brush.linearGradient(role.gradientColors))
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                listOf(XrPureWhite.copy(alpha = 0.45f), Color.Transparent)
                            ),
                            shape = RoundedCornerShape(15.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = role.icon,
                        contentDescription = role.title,
                        tint = XrPureWhite,
                        modifier = Modifier.size(27.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = role.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = XrPureWhite
                        )
                        StatusPill(text = role.code, accent = role.accentColor)
                    }
                    Text(
                        text = role.summary,
                        style = MaterialTheme.typography.bodySmall,
                        color = XrPureWhite.copy(alpha = 0.78f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                    contentDescription = "Open ${role.title}",
                    tint = role.accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            HorizontalDivider(
                color = role.accentColor.copy(alpha = 0.18f),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(text = modeLabel, accent = modeColor, leadingDot = !isSilent)
                    if (activeTaskCount > 0) {
                        StatusPill(text = "$activeTaskCount OPEN", accent = role.accentColor)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isSilent) "Silent" else "Active",
                        style = MaterialTheme.typography.labelSmall,
                        color = XrPureWhite.copy(alpha = 0.75f)
                    )
                    Switch(
                        checked = !isSilent,
                        onCheckedChange = { onToggleMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = XrPureWhite,
                            checkedTrackColor = role.accentColor,
                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            uncheckedTrackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                        modifier = Modifier.testTag("agent_mode_switch_${role.name.lowercase()}")
                    )
                }
            }
        }
    }
}

@Composable
fun CompactLogRow(
    entry: AgentLogEntry,
    modifier: Modifier = Modifier
) {
    val role = AgentRegistry.fromName(entry.role)
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, role.accentColor.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(role.gradientColors))
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${role.code} · ${entry.event}",
                        style = MaterialTheme.typography.labelSmall,
                        color = role.accentColor
                    )
                    Text(
                        text = formatTimestamp(entry.timestamp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = entry.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
