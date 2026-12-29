package com.example

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.agents.AgentRole
import com.example.ui.MainTab
import com.example.ui.MultiAgentViewModel
import com.example.ui.components.DispatchTaskDialog
import com.example.ui.screens.AgentConsoleScreen
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.MeetingRoomScreen
import com.example.ui.screens.QueueScreen
import com.example.ui.screens.shareTextReport
import com.example.ui.screens.workspaces.AgentWorkspaceHost
import com.example.ui.theme.XrCyan
import com.example.ui.theme.XrIndigo
import com.example.ui.theme.XrMultiAgentTheme
import com.example.ui.theme.XrPureWhite
import com.example.ui.theme.XrRoyalBlue
import com.example.ui.theme.XrViolet
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XrMultiAgentTheme {
                XrMultiAgentApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun XrMultiAgentApp(viewModel: MultiAgentViewModel = viewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val selectedAgent by viewModel.selectedAgent.collectAsStateWithLifecycle()
    val queueFilter by viewModel.queueFilter.collectAsStateWithLifecycle()
    val exportFormat by viewModel.exportFormat.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var showDispatchDialog by remember { mutableStateOf(false) }
    var dispatchInitialRole by remember { mutableStateOf(AgentRole.ADMIN) }
    var micEnabled by remember { mutableStateOf(false) }
    var videoEnabled by remember { mutableStateOf(false) }
    var pendingVoiceCapture by remember { mutableStateOf(false) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                .orEmpty()
            if (spoken.isNotBlank()) {
                viewModel.processVoiceIntent(spoken)
            }
        }
    }

    val launchVoiceCapture: () -> Unit = {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            viewModel.showMessage("Speech recognition unavailable on this device")
        } else {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to XR agents")
            }
            runCatching { speechLauncher.launch(intent) }
                .onFailure { viewModel.showMessage("Could not launch voice capture") }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val shouldCapture = pendingVoiceCapture
        pendingVoiceCapture = false
        if (granted) {
            micEnabled = true
            if (shouldCapture) {
                launchVoiceCapture()
            } else {
                viewModel.showMessage("Live audio ready")
            }
        } else {
            micEnabled = false
            viewModel.showMessage("Microphone permission denied")
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            videoEnabled = true
            viewModel.showMessage("Live camera enabled")
        } else {
            videoEnabled = false
            viewModel.showMessage("Camera permission denied")
        }
    }

    val toggleMic: () -> Unit = {
        pendingVoiceCapture = false
        if (micEnabled) {
            micEnabled = false
            viewModel.showMessage("Audio muted")
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                micEnabled = true
                viewModel.showMessage("Live audio ready")
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    val toggleVideo: () -> Unit = {
        if (videoEnabled) {
            videoEnabled = false
            viewModel.showMessage("Camera turned off")
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) {
                videoEnabled = true
                viewModel.showMessage("Live camera enabled")
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    val captureVoiceNow: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            micEnabled = true
            launchVoiceCapture()
        } else {
            pendingVoiceCapture = true
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = selectedAgent != null) {
        viewModel.closeAgentDetail()
    }

    BackHandler(enabled = selectedAgent == null && currentTab != MainTab.MEET) {
        viewModel.selectTab(MainTab.MEET)
    }

    val openDispatch: (AgentRole) -> Unit = { role ->
        dispatchInitialRole = role
        showDispatchDialog = true
    }

    val bgPreview = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_bg_mesh_1798568063173)
    } else null

    Box(modifier = Modifier.fillMaxSize()) {
        AsyncImage(
            model = R.drawable.img_bg_mesh_1798568063173,
            contentDescription = null,
            placeholder = bgPreview,
            error = bgPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x99060913),
                            Color(0xBB070B14),
                            Color(0xD8050811)
                        )
                    )
                )
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isExpanded = maxWidth >= 840.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = Color.Transparent,
                topBar = {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                val orbPreview = if (LocalInspectionMode.current) {
                                    painterResource(R.drawable.img_agent_orb_1798567885540)
                                } else null
                                AsyncImage(
                                    model = R.drawable.img_agent_orb_1798567885540,
                                    contentDescription = "XR Multi-Agent emblem",
                                    placeholder = orbPreview,
                                    error = orbPreview,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .border(1.dp, XrCyan.copy(alpha = 0.55f), CircleShape)
                                )
                                Column {
                                    Text(
                                        text = when {
                                            selectedAgent != null -> selectedAgent!!.title
                                            currentTab == MainTab.MEET -> "XR Meeting Room"
                                            currentTab == MainTab.CONSOLE -> stringResource(R.string.app_name)
                                            currentTab == MainTab.QUEUE -> "Task Queue"
                                            else -> "Export & Logs"
                                        },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = XrPureWhite
                                    )
                                    Text(
                                        text = when {
                                            selectedAgent != null -> "${selectedAgent!!.code} Workspace"
                                            currentTab == MainTab.MEET -> "4 agents ready · Live A/V"
                                            currentTab == MainTab.CONSOLE -> "Command Console"
                                            currentTab == MainTab.QUEUE -> "${uiState.pendingApprovalCount} pending approvals"
                                            else -> "agent_logs.json · ${uiState.logs.size} rows"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = XrCyan.copy(alpha = 0.92f)
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = XrPureWhite
                        )
                    )
                },
                snackbarHost = { SnackbarHost(snackbarHostState) },
                floatingActionButton = {
                    if (currentTab != MainTab.MEET || selectedAgent != null) {
                        val fabShape = RoundedCornerShape(18.dp)
                        val fabColors = listOf(XrCyan, XrRoyalBlue, XrViolet)
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .shadow(
                                    elevation = 14.dp,
                                    shape = fabShape,
                                    ambientColor = XrCyan.copy(alpha = 0.65f),
                                    spotColor = XrViolet.copy(alpha = 0.65f)
                                )
                                .clip(fabShape)
                                .background(Brush.linearGradient(fabColors))
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(XrPureWhite.copy(alpha = 0.55f), Color.Transparent)
                                    ),
                                    shape = fabShape
                                )
                                .clickable { openDispatch(selectedAgent ?: AgentRole.ADMIN) }
                                .testTag("main_dispatch_fab"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = stringResource(R.string.action_dispatch),
                                tint = XrPureWhite,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                },
                bottomBar = {
                    if (!isExpanded) {
                        NavigationBar(
                            containerColor = Color(0xD9090F1E),
                            tonalElevation = 0.dp
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab && selectedAgent == null
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            pendingApprovals = uiState.pendingApprovalCount
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = XrPureWhite,
                                        selectedTextColor = XrCyan,
                                        indicatorColor = XrIndigo.copy(alpha = 0.72f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isExpanded) {
                        NavigationRail(
                            containerColor = Color(0xC2090F1E)
                        ) {
                            MainTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            pendingApprovals = uiState.pendingApprovalCount
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("rail_${tab.name.lowercase()}")
                                )
                            }
                        }
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        if (selectedAgent != null && (!isExpanded || currentTab == MainTab.MEET)) {
                            AgentWorkspaceHost(
                                role = selectedAgent!!,
                                uiState = uiState,
                                showBackButton = true,
                                onBack = { viewModel.closeAgentDetail() },
                                onToggleMode = { viewModel.toggleAgentMode(it) },
                                onOpenDispatch = openDispatch,
                                onUpdateTaskStatus = { t, s -> viewModel.updateTaskStatus(t, s) },
                                onDeleteTask = { viewModel.deleteTask(it) },
                                onOpenExport = { viewModel.selectTab(MainTab.EXPORT) },
                                onAddSeoNote = { c, q, n, a -> viewModel.addSeoNote(c, q, n, a) },
                                onDeleteSeoNote = { viewModel.deleteSeoNote(it) },
                                onAddPosItem = { sku, lbl, qty, cents, tax ->
                                    viewModel.addPosItem(sku, lbl, qty, cents, tax)
                                },
                                onUpdatePosQuantity = { i, q -> viewModel.updatePosQuantity(i, q) },
                                onDeletePosItem = { viewModel.deletePosItem(it) },
                                onClearPosRegister = { viewModel.clearPosRegister() },
                                onSetTaxRate = { viewModel.setTaxRate(it) },
                                onSendPosSummary = { viewModel.sendReceiptSummaryToAdmin() },
                                onAddMediaItem = { u, d, m, p, t ->
                                    viewModel.addMediaItem(u, d, m, p, t)
                                },
                                onCycleMediaStatus = { viewModel.cycleMediaStatus(it) },
                                onUpdateMediaPreset = { i, p -> viewModel.updateMediaPreset(i, p) },
                                onDeleteMediaItem = { viewModel.deleteMediaItem(it) },
                                onAddVioTrigger = { p, r, a -> viewModel.addVioTrigger(p, r, a) },
                                onSetVioTriggerEnabled = { t, e -> viewModel.setVioTriggerEnabled(t, e) },
                                onDeleteVioTrigger = { viewModel.deleteVioTrigger(it) },
                                onProcessVoiceIntent = { viewModel.processVoiceIntent(it) },
                                onNotify = { viewModel.showMessage(it) }
                            )
                        } else {
                            when (currentTab) {
                                MainTab.MEET -> MeetingRoomScreen(
                                    uiState = uiState,
                                    micEnabled = micEnabled,
                                    videoEnabled = videoEnabled,
                                    onToggleMic = toggleMic,
                                    onToggleVideo = toggleVideo,
                                    onCaptureVoiceCommand = captureVoiceNow,
                                    onOpenAgent = { viewModel.openAgent(it) },
                                    onToggleAgentMode = { viewModel.toggleAgentMode(it) },
                                    onOpenDispatch = { openDispatch(AgentRole.ADMIN) },
                                    onShareReport = {
                                        val report = viewModel.buildReport(uiState, exportFormat)
                                        shareTextReport(context, "XR Multi-Agent Report", report)
                                        viewModel.logExport(exportFormat)
                                    }
                                )
                                MainTab.CONSOLE -> {
                                    if (isExpanded) {
                                        val activeRole = selectedAgent ?: AgentRole.ADMIN
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            AgentConsoleScreen(
                                                uiState = uiState,
                                                selectedAgent = activeRole,
                                                onSelectAgent = { viewModel.openAgent(it) },
                                                onToggleMode = { viewModel.toggleAgentMode(it) },
                                                onQuickDispatch = { role, cmd ->
                                                    viewModel.dispatchCommand(role, cmd)
                                                },
                                                onOpenDispatchDialog = { openDispatch(activeRole) },
                                                modifier = Modifier.width(380.dp)
                                            )
                                            VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                            AgentWorkspaceHost(
                                                role = activeRole,
                                                uiState = uiState,
                                                showBackButton = false,
                                                onBack = {},
                                                onToggleMode = { viewModel.toggleAgentMode(it) },
                                                onOpenDispatch = openDispatch,
                                                onUpdateTaskStatus = { t, s -> viewModel.updateTaskStatus(t, s) },
                                                onDeleteTask = { viewModel.deleteTask(it) },
                                                onOpenExport = { viewModel.selectTab(MainTab.EXPORT) },
                                                onAddSeoNote = { c, q, n, a -> viewModel.addSeoNote(c, q, n, a) },
                                                onDeleteSeoNote = { viewModel.deleteSeoNote(it) },
                                                onAddPosItem = { sku, lbl, qty, cents, tax ->
                                                    viewModel.addPosItem(sku, lbl, qty, cents, tax)
                                                },
                                                onUpdatePosQuantity = { i, q -> viewModel.updatePosQuantity(i, q) },
                                                onDeletePosItem = { viewModel.deletePosItem(it) },
                                                onClearPosRegister = { viewModel.clearPosRegister() },
                                                onSetTaxRate = { viewModel.setTaxRate(it) },
                                                onSendPosSummary = { viewModel.sendReceiptSummaryToAdmin() },
                                                onAddMediaItem = { u, d, m, p, t ->
                                                    viewModel.addMediaItem(u, d, m, p, t)
                                                },
                                                onCycleMediaStatus = { viewModel.cycleMediaStatus(it) },
                                                onUpdateMediaPreset = { i, p -> viewModel.updateMediaPreset(i, p) },
                                                onDeleteMediaItem = { viewModel.deleteMediaItem(it) },
                                                onAddVioTrigger = { p, r, a -> viewModel.addVioTrigger(p, r, a) },
                                                onSetVioTriggerEnabled = { t, e -> viewModel.setVioTriggerEnabled(t, e) },
                                                onDeleteVioTrigger = { viewModel.deleteVioTrigger(it) },
                                                onProcessVoiceIntent = { viewModel.processVoiceIntent(it) },
                                                onNotify = { viewModel.showMessage(it) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    } else {
                                        AgentConsoleScreen(
                                            uiState = uiState,
                                            selectedAgent = null,
                                            onSelectAgent = { viewModel.openAgent(it) },
                                            onToggleMode = { viewModel.toggleAgentMode(it) },
                                            onQuickDispatch = { role, cmd ->
                                                viewModel.dispatchCommand(role, cmd)
                                            },
                                            onOpenDispatchDialog = { openDispatch(AgentRole.ADMIN) }
                                        )
                                    }
                                }
                                MainTab.QUEUE -> QueueScreen(
                                    uiState = uiState,
                                    filter = queueFilter,
                                    onFilterChange = { viewModel.setQueueFilter(it) },
                                    onUpdateStatus = { t, s -> viewModel.updateTaskStatus(t, s) },
                                    onDeleteTask = { viewModel.deleteTask(it) },
                                    onClearFinished = { viewModel.clearFinishedTasks() },
                                    onOpenDispatchDialog = { openDispatch(AgentRole.ADMIN) }
                                )
                                MainTab.EXPORT -> ExportScreen(
                                    uiState = uiState,
                                    format = exportFormat,
                                    onFormatChange = { viewModel.setExportFormat(it) },
                                    buildReport = { s, f -> viewModel.buildReport(s, f) },
                                    onLogExport = { viewModel.logExport(it) },
                                    onClearLogs = { viewModel.clearLogs() },
                                    onNotify = { msg -> viewModel.showMessage(msg) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDispatchDialog) {
        DispatchTaskDialog(
            initialRole = dispatchInitialRole,
            onDismiss = { showDispatchDialog = false },
            onDispatch = { role, cmd, payload, priority, requiresApproval ->
                viewModel.dispatchCommand(
                    role = role,
                    command = cmd,
                    payload = payload,
                    priority = priority,
                    requiresApproval = requiresApproval
                )
            }
        )
    }
}

@Composable
private fun TabIconWithBadge(
    tab: MainTab,
    selected: Boolean,
    pendingApprovals: Int
) {
    val icon = when (tab) {
        MainTab.MEET -> if (selected) Icons.Rounded.Groups else Icons.Outlined.Groups
        MainTab.CONSOLE -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
        MainTab.QUEUE -> if (selected) Icons.Rounded.FormatListBulleted else Icons.Outlined.FormatListBulleted
        MainTab.EXPORT -> if (selected) Icons.Rounded.Description else Icons.Outlined.Description
    }

    if (tab == MainTab.QUEUE && pendingApprovals > 0) {
        BadgedBox(
            badge = {
                Badge { Text(pendingApprovals.toString()) }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}
