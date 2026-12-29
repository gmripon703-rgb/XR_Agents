package com.example.ui.screens.workspaces

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.agents.AgentRegistry
import com.example.agents.AgentRole
import com.example.data.VioTriggerEntity
import com.example.ui.components.EmptyWorkspaceCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.XrViolet
import java.util.Locale

@Composable
fun VioWorkspace(
    triggers: List<VioTriggerEntity>,
    lastCapturedText: String,
    onAddTrigger: (phrase: String, targetRole: AgentRole, actionTemplate: String) -> Unit,
    onSetEnabled: (VioTriggerEntity, Boolean) -> Unit,
    onDeleteTrigger: (VioTriggerEntity) -> Unit,
    onProcessIntent: (String) -> Unit,
    onNotify: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var phraseInput by remember { mutableStateOf("") }
    var actionTemplate by remember { mutableStateOf("") }
    var selectedTarget by remember { mutableStateOf(AgentRole.ADMIN) }
    var manualIntent by remember { mutableStateOf("") }
    var ruleError by remember { mutableStateOf<String?>(null) }

    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty()
            if (spoken.isNotBlank()) {
                onProcessIntent(spoken)
            }
        }
    }

    val startVoiceCapture: () -> Unit = {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onNotify("Speech recognition unavailable — use manual intent input below.")
        } else {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak a Vio trigger phrase")
            }
            runCatching { speechLauncher.launch(intent) }
                .onFailure { onNotify("No voice activity found — use manual intent input.") }
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceCapture()
        } else {
            onNotify("Microphone permission denied — you can still run triggers by text.")
        }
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
                border = BorderStroke(1.dp, XrViolet.copy(alpha = 0.4f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Voice / Intent Capture",
                        style = MaterialTheme.typography.titleMedium,
                        color = XrViolet
                    )
                    com.example.ui.components.GradientGraphicButton(
                        text = "Listen with Microphone",
                        icon = Icons.Rounded.Mic,
                        colors = listOf(XrViolet, com.example.ui.theme.XrIndigo),
                        onClick = {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (hasPermission) {
                                startVoiceCapture()
                            } else {
                                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vio_mic_button")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = manualIntent,
                            onValueChange = { manualIntent = it },
                            label = { Text("Run intent phrase") },
                            placeholder = { Text("e.g. run pos check") },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("vio_intent_input")
                        )
                        com.example.ui.components.GradientIconAction(
                            icon = Icons.Rounded.PlayArrow,
                            contentDescription = "Run intent",
                            colors = listOf(XrViolet, com.example.ui.theme.XrIndigo),
                            onClick = {
                                if (manualIntent.isNotBlank()) {
                                    onProcessIntent(manualIntent)
                                    manualIntent = ""
                                }
                            },
                            enabled = manualIntent.isNotBlank(),
                            modifier = Modifier.testTag("vio_run_intent_button")
                        )
                    }

                    if (lastCapturedText.isNotBlank()) {
                        Text(
                            text = "Last captured: \"$lastCapturedText\"",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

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
                        text = "Bind Local Trigger Rule",
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = phraseInput,
                        onValueChange = {
                            phraseInput = it
                            ruleError = null
                        },
                        label = { Text("Spoken / text phrase") },
                        placeholder = { Text("e.g. check register") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vio_phrase_input")
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AgentRegistry.all.forEach { role ->
                            FilterChip(
                                selected = selectedTarget == role,
                                onClick = { selectedTarget = role },
                                label = { Text(role.title) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = role.accentColor.copy(alpha = 0.22f),
                                    selectedLabelColor = role.accentColor
                                )
                            )
                        }
                    }
                    OutlinedTextField(
                        value = actionTemplate,
                        onValueChange = {
                            actionTemplate = it
                            ruleError = null
                        },
                        label = { Text("Routed command template") },
                        placeholder = { Text(selectedTarget.defaultQuickCommand) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vio_template_input")
                    )
                    if (ruleError != null) {
                        Text(
                            text = ruleError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                    com.example.ui.components.TintedActionButton(
                        text = "Save Trigger Rule",
                        accent = XrViolet,
                        onClick = {
                            if (phraseInput.isBlank() || actionTemplate.isBlank()) {
                                ruleError = "Enter both a trigger phrase and action command."
                            } else {
                                onAddTrigger(phraseInput, selectedTarget, actionTemplate)
                                phraseInput = ""
                                actionTemplate = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("vio_add_rule_button")
                    )
                }
            }
        }

        item {
            SectionHeader(title = "TRIGGER RULES (${triggers.size})")
        }

        if (triggers.isEmpty()) {
            item {
                EmptyWorkspaceCard(
                    icon = Icons.Rounded.GraphicEq,
                    title = "No voice triggers bound",
                    message = "Bind a spoken phrase above to automatically route tasks to any agent.",
                    accent = XrViolet
                )
            }
        } else {
            items(triggers, key = { it.id }) { rule ->
                val role = AgentRegistry.fromName(rule.targetRole)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusPill(text = role.code, accent = role.accentColor)
                                Text(
                                    text = "${rule.hitCount} hits",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = "\"${rule.phrase}\"",
                                style = MaterialTheme.typography.titleSmall,
                                color = XrViolet
                            )
                            Text(
                                text = rule.actionTemplate,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = rule.enabled,
                            onCheckedChange = { onSetEnabled(rule, it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.background,
                                checkedTrackColor = XrViolet
                            )
                        )
                        IconButton(onClick = { onDeleteTrigger(rule) }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete trigger rule",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
