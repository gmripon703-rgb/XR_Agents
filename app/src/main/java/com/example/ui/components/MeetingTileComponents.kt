package com.example.ui.components

import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.agents.AgentRole
import com.example.ui.theme.XrCoral
import com.example.ui.theme.XrCyan
import com.example.ui.theme.XrEmerald
import com.example.ui.theme.XrIndigo
import com.example.ui.theme.XrMagenta
import com.example.ui.theme.XrPureWhite
import com.example.ui.theme.XrRoyalBlue
import com.example.ui.theme.XrViolet
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun AgentVideoTile(
    role: AgentRole,
    isActiveLead: Boolean,
    taskCount: Int,
    onTileClick: () -> Unit,
    onToggleMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tileShape = RoundedCornerShape(22.dp)
    val transition = rememberInfiniteTransition(label = "wave_${role.name}")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_${role.name}"
    )

    val borderBrush = if (isActiveLead) {
        Brush.linearGradient(listOf(role.accentColor, XrEmerald, role.secondaryAccentColor))
    } else {
        Brush.linearGradient(
            listOf(role.accentColor.copy(alpha = 0.55f), role.secondaryAccentColor.copy(alpha = 0.25f))
        )
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (isActiveLead) 14.dp else 6.dp,
                shape = tileShape,
                ambientColor = role.accentColor.copy(alpha = 0.45f),
                spotColor = role.secondaryAccentColor.copy(alpha = 0.45f)
            )
            .clip(tileShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        role.accentColor.copy(alpha = if (isActiveLead) 0.40f else 0.24f),
                        Color(0xFF0E1629),
                        role.secondaryAccentColor.copy(alpha = if (isActiveLead) 0.34f else 0.20f)
                    )
                )
            )
            .border(
                width = if (isActiveLead) 2.2.dp else 1.2.dp,
                brush = borderBrush,
                shape = tileShape
            )
            .clickable(onClick = onTileClick)
            .testTag("meeting_tile_${role.name.lowercase()}")
    ) {
        // Decorative studio lighting backdrop circles
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        role.accentColor.copy(alpha = if (isActiveLead) 0.42f else 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.42f),
                    radius = size.minDimension * 0.65f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.42f),
                radius = size.minDimension * 0.65f
            )
            drawCircle(
                color = XrPureWhite.copy(alpha = 0.06f),
                radius = size.minDimension * 0.48f,
                center = Offset(size.width * 0.85f, size.height * 0.14f)
            )
        }

        // Top row: Live / Ready pill + Task count / expand
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (isActiveLead) XrEmerald.copy(alpha = 0.28f)
                        else Color(0x990A1020)
                    )
                    .border(
                        1.dp,
                        if (isActiveLead) XrEmerald else XrPureWhite.copy(alpha = 0.22f),
                        RoundedCornerShape(50)
                    )
                    .clickable(onClick = onToggleMode)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isActiveLead) XrEmerald else role.accentColor)
                    )
                    Text(
                        text = if (isActiveLead) "LIVE" else "READY",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = XrPureWhite
                    )
                }
            }

            if (taskCount > 0) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.linearGradient(role.gradientColors))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "$taskCount",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = XrPureWhite
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0x66060913)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OpenInNew,
                        contentDescription = "Open ${role.title}",
                        tint = XrPureWhite.copy(alpha = 0.85f),
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        // Center portrait avatar badge + animated active halo ring
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier.size(78.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isActiveLead) {
                    val ringScale = 1f + (abs(sin(pulse)) * 0.08f)
                    Box(
                        modifier = Modifier
                            .size((74 * ringScale).dp)
                            .clip(CircleShape)
                            .border(2.dp, role.accentColor.copy(alpha = 0.7f), CircleShape)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .shadow(12.dp, CircleShape, ambientColor = role.accentColor, spotColor = role.secondaryAccentColor)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(role.gradientColors))
                        .border(2.dp, XrPureWhite.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = role.icon,
                        contentDescription = "${role.title} avatar",
                        tint = XrPureWhite,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }

            if (isActiveLead) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.height(14.dp)
                ) {
                    repeat(5) { idx ->
                        val h = 5f + abs(sin(pulse + idx * 0.9f)) * 9f
                        Box(
                            modifier = Modifier
                                .width(3.5.dp)
                                .height(h.dp)
                                .clip(RoundedCornerShape(50))
                                .background(role.accentColor)
                        )
                    }
                }
            } else {
                Text(
                    text = role.code,
                    style = MaterialTheme.typography.labelSmall,
                    color = XrPureWhite.copy(alpha = 0.72f)
                )
            }
        }

        // Bottom name bar (Zoom-style frosted name tag + mic state icon)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color(0xCC060A14))
                    )
                )
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x99060913))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = role.title,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = XrPureWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(
                        if (isActiveLead) role.accentColor.copy(alpha = 0.35f)
                        else Color(0x99060913)
                    )
                    .clickable(onClick = onToggleMode),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isActiveLead) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                    contentDescription = if (isActiveLead) "Active mic" else "Silent mode",
                    tint = if (isActiveLead) XrEmerald else XrPureWhite.copy(alpha = 0.65f),
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
fun HostCameraPreview(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isPreview = LocalInspectionMode.current

    if (isPreview) {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(listOf(XrRoyalBlue, XrViolet))
            ),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.Videocam, contentDescription = null, tint = XrPureWhite)
        }
        return
    }

    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }

    var bindFailed by remember { androidx.compose.runtime.mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        var boundProvider: ProcessCameraProvider? = null
        providerFuture.addListener({
            runCatching {
                val cameraProvider = providerFuture.get()
                boundProvider = cameraProvider
                val hasFront = cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)
                val hasBack = cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA)
                if (!hasFront && !hasBack) {
                    bindFailed = true
                    return@runCatching
                }
                val preview = Preview.Builder().build().also {
                    it.surfaceProvider = previewView.surfaceProvider
                }
                val selector = if (hasFront) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(lifecycleOwner, selector, preview)
                bindFailed = false
            }.onFailure {
                bindFailed = true
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            runCatching { boundProvider?.unbindAll() }
        }
    }

    if (bindFailed) {
        Box(
            modifier = modifier.background(
                Brush.linearGradient(listOf(XrRoyalBlue, XrViolet))
            ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.VideocamOff,
                contentDescription = "Camera unavailable",
                tint = XrPureWhite.copy(alpha = 0.85f),
                modifier = Modifier.size(22.dp)
            )
        }
    } else {
        AndroidView(
            factory = { previewView },
            modifier = modifier
        )
    }
}

@Composable
fun ZoomControlDock(
    micOn: Boolean,
    videoOn: Boolean,
    onToggleMic: () -> Unit,
    onToggleVideo: () -> Unit,
    onDispatchClick: () -> Unit,
    onAdminClick: () -> Unit,
    onShareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0xD90A1122))
            .border(
                1.dp,
                Brush.linearGradient(listOf(XrCyan.copy(alpha = 0.45f), XrViolet.copy(alpha = 0.40f))),
                RoundedCornerShape(24.dp)
            )
            .padding(horizontal = 10.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CallDockButton(
                icon = if (micOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                label = if (micOn) "Audio" else "Muted",
                colors = if (micOn) listOf(XrEmerald, XrCyan) else listOf(XrCoral, XrMagenta),
                onClick = onToggleMic,
                modifier = Modifier.testTag("meet_mic_button")
            )
            CallDockButton(
                icon = if (videoOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                label = if (videoOn) "Video" else "Cam Off",
                colors = if (videoOn) listOf(XrCyan, XrRoyalBlue) else listOf(Color(0xFF334155), Color(0xFF1E293B)),
                onClick = onToggleVideo,
                modifier = Modifier.testTag("meet_video_button")
            )
            CallDockButton(
                icon = Icons.Rounded.AddComment,
                label = "Command",
                colors = listOf(XrViolet, XrIndigo),
                onClick = onDispatchClick,
                modifier = Modifier.testTag("meet_command_button")
            )
            CallDockButton(
                icon = Icons.Rounded.AdminPanelSettings,
                label = "Admin",
                colors = listOf(XrCyan, XrIndigo),
                onClick = onAdminClick,
                modifier = Modifier.testTag("meet_admin_button")
            )
            CallDockButton(
                icon = Icons.Rounded.Share,
                label = "Share",
                colors = listOf(XrEmerald, Color(0xFF0D9488)),
                onClick = onShareClick,
                modifier = Modifier.testTag("meet_share_button")
            )
        }
    }
}

@Composable
private fun CallDockButton(
    icon: ImageVector,
    label: String,
    colors: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(8.dp, CircleShape, ambientColor = colors.first().copy(alpha = 0.55f), spotColor = colors.last().copy(alpha = 0.55f))
                .clip(CircleShape)
                .background(Brush.linearGradient(colors))
                .border(1.dp, XrPureWhite.copy(alpha = 0.35f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = XrPureWhite,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = XrPureWhite.copy(alpha = 0.88f),
            maxLines = 1
        )
    }
}
