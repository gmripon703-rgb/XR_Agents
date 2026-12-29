package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.agents.AgentRole
import com.example.ui.MultiAgentUiState
import com.example.ui.components.AgentVideoTile
import com.example.ui.components.HostCameraPreview
import com.example.ui.components.StatusPill
import com.example.ui.components.ZoomControlDock
import com.example.ui.theme.XrAmber
import com.example.ui.theme.XrCyan
import com.example.ui.theme.XrEmerald
import com.example.ui.theme.XrPureWhite
import com.example.ui.theme.XrRoyalBlue
import com.example.ui.theme.XrViolet
import kotlinx.coroutines.delay
import java.util.Locale

private val CONFERENCE_AGENTS = listOf(
    AgentRole.SEO_SEARCH,
    AgentRole.POS,
    AgentRole.MULTIMEDIA,
    AgentRole.VIO
)

@Composable
fun MeetingRoomScreen(
    uiState: MultiAgentUiState,
    micEnabled: Boolean,
    videoEnabled: Boolean,
    onToggleMic: () -> Unit,
    onToggleVideo: () -> Unit,
    onCaptureVoiceCommand: () -> Unit,
    onOpenAgent: (AgentRole) -> Unit,
    onToggleAgentMode: (AgentRole) -> Unit,
    onOpenDispatch: () -> Unit,
    onShareReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    var seconds by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            seconds++
        }
    }
    val clockLabel = remember(seconds) {
        String.format(Locale.US, "%02d:%02d", seconds / 60, seconds % 60)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HostConferenceStrip(
            clockLabel = clockLabel,
            activeNodes = uiState.activeLeadCount,
            approvalCount = uiState.pendingApprovalCount,
            videoOn = videoEnabled,
            micOn = micEnabled,
            onSpeakClick = onCaptureVoiceCommand,
            onOpenAdmin = { onOpenAgent(AgentRole.ADMIN) }
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CONFERENCE_AGENTS.take(2).forEach { agent ->
                    AgentVideoTile(
                        role = agent,
                        isActiveLead = !uiState.isSilent(agent),
                        taskCount = uiState.taskCountFor(agent),
                        onTileClick = { onOpenAgent(agent) },
                        onToggleMode = { onToggleAgentMode(agent) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CONFERENCE_AGENTS.drop(2).forEach { agent ->
                    AgentVideoTile(
                        role = agent,
                        isActiveLead = !uiState.isSilent(agent),
                        taskCount = uiState.taskCountFor(agent),
                        onTileClick = { onOpenAgent(agent) },
                        onToggleMode = { onToggleAgentMode(agent) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }

        ZoomControlDock(
            micOn = micEnabled,
            videoOn = videoEnabled,
            onToggleMic = onToggleMic,
            onToggleVideo = onToggleVideo,
            onDispatchClick = onOpenDispatch,
            onAdminClick = { onOpenAgent(AgentRole.ADMIN) },
            onShareClick = onShareReport,
            modifier = Modifier.padding(bottom = 4.dp)
        )
    }
}

@Composable
private fun HostConferenceStrip(
    clockLabel: String,
    activeNodes: Int,
    approvalCount: Int,
    videoOn: Boolean,
    micOn: Boolean,
    onSpeakClick: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val previewOrb = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_agent_orb_1798567885540)
    } else null

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 92.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        XrCyan.copy(alpha = 0.25f),
                        Color(0xD60C1428),
                        XrViolet.copy(alpha = 0.26f)
                    )
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(listOf(XrCyan.copy(alpha = 0.6f), XrViolet.copy(alpha = 0.5f))),
                RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onOpenAdmin)
            .testTag("meet_host_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(listOf(XrRoyalBlue, XrViolet)))
                    .border(
                        1.5.dp,
                        if (videoOn) XrEmerald else XrCyan.copy(alpha = 0.6f),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (videoOn) {
                    HostCameraPreview(modifier = Modifier.fillMaxSize())
                } else {
                    AsyncImage(
                        model = R.drawable.img_agent_orb_1798567885540,
                        contentDescription = "Admin Host Avatar",
                        placeholder = previewOrb,
                        error = previewOrb,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0xB3060913)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VideocamOff,
                            contentDescription = "Camera off",
                            tint = XrPureWhite,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StatusPill(text = "LIVE · $clockLabel", accent = XrEmerald, leadingDot = true)
                    if (approvalCount > 0) {
                        StatusPill(text = "$approvalCount GATE", accent = XrAmber)
                    }
                }
                Text(
                    text = "Admin Host · XR Room",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = XrPureWhite
                )
                Text(
                    text = "$activeNodes active · Tap any tile to open agent",
                    style = MaterialTheme.typography.bodySmall,
                    color = XrPureWhite.copy(alpha = 0.78f),
                    maxLines = 1
                )
            }

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            if (micOn) listOf(XrEmerald, XrCyan) else listOf(XrViolet, XrRoyalBlue)
                        )
                    )
                    .border(1.dp, XrPureWhite.copy(alpha = 0.4f), CircleShape)
                    .clickable(onClick = onSpeakClick)
                    .testTag("meet_voice_speak_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (micOn) Icons.Rounded.GraphicEq else Icons.Rounded.Mic,
                    contentDescription = "Speak voice command",
                    tint = XrPureWhite,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
