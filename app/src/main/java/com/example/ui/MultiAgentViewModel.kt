package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agents.AgentLogEntry
import com.example.agents.AgentRegistry
import com.example.agents.AgentRole
import com.example.agents.TaskPriority
import com.example.agents.TaskStatus
import com.example.data.AgentConfigEntity
import com.example.data.AgentTaskEntity
import com.example.data.MediaQueueItemEntity
import com.example.data.MultiAgentRepository
import com.example.data.PosLineItemEntity
import com.example.data.SeoNoteEntity
import com.example.data.VioTriggerEntity
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class MainTab(val label: String) {
    MEET("Meet"),
    CONSOLE("Console"),
    QUEUE("Queue"),
    EXPORT("Export")
}

enum class QueueFilter(val label: String) {
    ALL("All"),
    PENDING("Approval"),
    ACTIVE("Queued"),
    DONE("Done")
}

enum class ExportFormat(val label: String) {
    MARKDOWN("Markdown"),
    PLAIN_TEXT("Plain Text")
}

data class MultiAgentUiState(
    val configs: Map<AgentRole, AgentConfigEntity> = emptyMap(),
    val tasks: List<AgentTaskEntity> = emptyList(),
    val seoNotes: List<SeoNoteEntity> = emptyList(),
    val posItems: List<PosLineItemEntity> = emptyList(),
    val mediaQueue: List<MediaQueueItemEntity> = emptyList(),
    val vioTriggers: List<VioTriggerEntity> = emptyList(),
    val logs: List<AgentLogEntry> = emptyList(),
    val taxRatePercent: Double = 8.25,
    val logFilePath: String = "",
    val lastCapturedVoiceText: String = ""
) {
    fun isSilent(role: AgentRole): Boolean =
        configs[role]?.silentMode ?: role.silentByDefault

    val activeLeadCount: Int
        get() = AgentRegistry.all.count { !isSilent(it) }

    val pendingApprovalCount: Int
        get() = tasks.count { it.status == TaskStatus.NEEDS_APPROVAL.name }

    val queuedTaskCount: Int
        get() = tasks.count {
            it.status == TaskStatus.QUEUED.name || it.status == TaskStatus.APPROVED.name
        }

    val posSubtotalCents: Long
        get() = posItems.sumOf { it.unitPriceCents * it.quantity }

    val posTaxCents: Long
        get() = posItems
            .filter { it.taxable }
            .sumOf { (it.unitPriceCents * it.quantity * taxRatePercent / 100.0).toLong() }

    val posGrandTotalCents: Long
        get() = posSubtotalCents + posTaxCents

    fun taskCountFor(role: AgentRole): Int =
        tasks.count {
            it.targetRole == role.name &&
                it.status != TaskStatus.COMPLETED.name &&
                it.status != TaskStatus.REJECTED.name
        }
}

private data class CoreRecords(
    val configs: List<AgentConfigEntity>,
    val tasks: List<AgentTaskEntity>,
    val seoNotes: List<SeoNoteEntity>,
    val posItems: List<PosLineItemEntity>,
    val mediaQueue: List<MediaQueueItemEntity>,
    val vioTriggers: List<VioTriggerEntity>
)

class MultiAgentViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = MultiAgentRepository(application)

    private val _taxRatePercent = MutableStateFlow(8.25)
    private val _lastVoiceText = MutableStateFlow("")
    private val _currentTab = MutableStateFlow(MainTab.MEET)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _selectedAgent = MutableStateFlow<AgentRole?>(null)
    val selectedAgent: StateFlow<AgentRole?> = _selectedAgent.asStateFlow()

    private val _queueFilter = MutableStateFlow(QueueFilter.ALL)
    val queueFilter: StateFlow<QueueFilter> = _queueFilter.asStateFlow()

    private val _exportFormat = MutableStateFlow(ExportFormat.MARKDOWN)
    val exportFormat: StateFlow<ExportFormat> = _exportFormat.asStateFlow()

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val coreRecordsFlow = combine(
        repository.agentConfigs,
        repository.tasks,
        repository.seoNotes,
        repository.posItems,
        repository.mediaQueue
    ) { configs, tasks, seoNotes, posItems, media ->
        CoreRecords(
            configs = configs,
            tasks = tasks,
            seoNotes = seoNotes,
            posItems = posItems,
            mediaQueue = media,
            vioTriggers = emptyList()
        )
    }.combine(repository.vioTriggers) { records, triggers ->
        records.copy(vioTriggers = triggers)
    }

    val uiState: StateFlow<MultiAgentUiState> = combine(
        coreRecordsFlow,
        repository.logs,
        _taxRatePercent,
        _lastVoiceText
    ) { records, logs, taxRate, voiceText ->
        MultiAgentUiState(
            configs = records.configs.associateBy { AgentRegistry.fromName(it.roleName) },
            tasks = records.tasks,
            seoNotes = records.seoNotes,
            posItems = records.posItems,
            mediaQueue = records.mediaQueue,
            vioTriggers = records.vioTriggers,
            logs = logs,
            taxRatePercent = taxRate,
            logFilePath = repository.logFilePath,
            lastCapturedVoiceText = voiceText
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MultiAgentUiState(logFilePath = repository.logFilePath)
    )

    init {
        viewModelScope.launch {
            repository.initialize()
        }
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
        if (tab != MainTab.CONSOLE && tab != MainTab.MEET) {
            _selectedAgent.value = null
        } else if (tab == MainTab.MEET) {
            _selectedAgent.value = null
        }
    }

    fun openAgent(role: AgentRole) {
        _selectedAgent.value = role
    }

    fun closeAgentDetail() {
        _selectedAgent.value = null
    }

    fun setQueueFilter(filter: QueueFilter) {
        _queueFilter.value = filter
    }

    fun setExportFormat(format: ExportFormat) {
        _exportFormat.value = format
    }

    fun setTaxRate(ratePercent: Double) {
        _taxRatePercent.value = ratePercent.coerceIn(0.0, 25.0)
    }

    fun showMessage(message: String) {
        _events.tryEmit(message)
    }

    fun toggleAgentMode(role: AgentRole) {
        val currentSilent = uiState.value.isSilent(role)
        viewModelScope.launch {
            repository.setAgentSilentMode(role, !currentSilent)
            val newMode = if (!currentSilent) "Local / Silent" else "Active Lead"
            _events.emit("${role.title} → $newMode")
        }
    }

    fun dispatchCommand(
        role: AgentRole,
        command: String,
        payload: String = "",
        priority: TaskPriority = TaskPriority.NORMAL,
        requiresApproval: Boolean = false,
        source: String = "Console"
    ) {
        viewModelScope.launch {
            val result = repository.dispatchTask(
                role = role,
                command = command,
                payload = payload,
                priority = priority,
                requiresApproval = requiresApproval,
                source = source,
                silentMode = uiState.value.isSilent(role)
            )
            _events.emit(result.summary)
        }
    }

    fun updateTaskStatus(task: AgentTaskEntity, status: TaskStatus) {
        viewModelScope.launch {
            repository.updateTaskStatus(task, status)
            _events.emit("Marked ${status.label}")
        }
    }

    fun deleteTask(task: AgentTaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
            _events.emit("Task removed")
        }
    }

    fun clearFinishedTasks() {
        viewModelScope.launch {
            repository.clearFinishedTasks()
            _events.emit("Cleared finished tasks")
        }
    }

    fun addSeoNote(
        clusterTitle: String,
        queryDraft: String,
        serpNote: String,
        routeForApproval: Boolean
    ) {
        viewModelScope.launch {
            repository.addSeoNote(clusterTitle, queryDraft, serpNote, routeForApproval)
            _events.emit(
                if (routeForApproval) "SEO cluster sent for Admin approval" else "SEO cluster saved"
            )
        }
    }

    fun deleteSeoNote(note: SeoNoteEntity) {
        viewModelScope.launch {
            repository.deleteSeoNote(note)
        }
    }

    fun addPosItem(
        sku: String,
        label: String,
        quantity: Int,
        unitPriceCents: Long,
        taxable: Boolean
    ) {
        viewModelScope.launch {
            repository.addPosItem(sku, label, quantity, unitPriceCents, taxable)
            _events.emit("SKU added to register")
        }
    }

    fun updatePosQuantity(item: PosLineItemEntity, newQty: Int) {
        viewModelScope.launch {
            repository.updatePosItemQuantity(item, newQty)
        }
    }

    fun deletePosItem(item: PosLineItemEntity) {
        viewModelScope.launch {
            repository.deletePosItem(item)
        }
    }

    fun clearPosRegister() {
        viewModelScope.launch {
            repository.clearPosRegister()
            _events.emit("Register cleared")
        }
    }

    fun sendReceiptSummaryToAdmin() {
        val state = uiState.value
        if (state.posItems.isEmpty()) {
            _events.tryEmit("Add at least one SKU first")
            return
        }
        val summary = buildPosSummaryText(state)
        dispatchCommand(
            role = AgentRole.POS,
            command = "Receipt summary (${state.posItems.size} SKUs, ${formatCurrency(state.posGrandTotalCents)})",
            payload = summary,
            priority = TaskPriority.NORMAL,
            requiresApproval = true,
            source = "POS Register"
        )
    }

    fun addMediaItem(
        uriString: String,
        displayName: String,
        mimeType: String,
        preset: String,
        tags: String
    ) {
        viewModelScope.launch {
            repository.addMediaItem(uriString, displayName, mimeType, preset, tags)
            _events.emit("Queued media asset")
        }
    }

    fun cycleMediaStatus(item: MediaQueueItemEntity) {
        val next = when (item.status) {
            "QUEUED" -> "READY"
            "READY" -> "ARCHIVED"
            else -> "QUEUED"
        }
        viewModelScope.launch {
            repository.updateMediaItem(item.copy(status = next))
            _events.emit("${item.displayName} → $next")
        }
    }

    fun updateMediaPreset(item: MediaQueueItemEntity, preset: String) {
        viewModelScope.launch {
            repository.updateMediaItem(item.copy(preset = preset))
        }
    }

    fun deleteMediaItem(item: MediaQueueItemEntity) {
        viewModelScope.launch {
            repository.deleteMediaItem(item)
        }
    }

    fun addVioTrigger(phrase: String, targetRole: AgentRole, actionTemplate: String) {
        viewModelScope.launch {
            repository.addVioTrigger(phrase, targetRole, actionTemplate)
            _events.emit("Trigger rule bound to ${targetRole.title}")
        }
    }

    fun setVioTriggerEnabled(trigger: VioTriggerEntity, enabled: Boolean) {
        viewModelScope.launch {
            repository.setVioTriggerEnabled(trigger, enabled)
        }
    }

    fun deleteVioTrigger(trigger: VioTriggerEntity) {
        viewModelScope.launch {
            repository.deleteVioTrigger(trigger)
        }
    }

    fun processVoiceIntent(rawText: String) {
        val cleaned = rawText.trim()
        if (cleaned.isEmpty()) return
        _lastVoiceText.value = cleaned
        val lower = cleaned.lowercase(Locale.US)
        val matched = uiState.value.vioTriggers.firstOrNull {
            it.enabled && lower.contains(it.phrase.lowercase(Locale.US))
        }
        viewModelScope.launch {
            if (matched != null) {
                repository.recordVioTriggerHit(matched)
                val role = AgentRegistry.fromName(matched.targetRole)
                repository.dispatchTask(
                    role = role,
                    command = matched.actionTemplate.ifBlank { cleaned },
                    payload = "Matched Vio phrase: \"${matched.phrase}\"\nUtterance: \"$cleaned\"",
                    priority = TaskPriority.HIGH,
                    requiresApproval = false,
                    source = "Vio Trigger",
                    silentMode = uiState.value.isSilent(role)
                )
                _events.emit("Vio fired \"${matched.phrase}\" → ${role.title}")
            } else {
                repository.dispatchTask(
                    role = AgentRole.VIO,
                    command = cleaned,
                    payload = "Unmatched voice/intent capture routed to Vio inbox.",
                    priority = TaskPriority.NORMAL,
                    requiresApproval = false,
                    source = "Vio Voice",
                    silentMode = uiState.value.isSilent(AgentRole.VIO)
                )
                _events.emit("Logged to Vio inbox (no rule matched)")
            }
        }
    }

    fun logExport(format: ExportFormat) {
        viewModelScope.launch {
            repository.logExportEvent(format.label)
        }
    }

    fun clearLogs() {
        viewModelScope.launch {
            repository.clearLogs()
            _events.emit("Cleared agent_logs.json")
        }
    }

    fun buildReport(state: MultiAgentUiState, format: ExportFormat): String {
        val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val isMd = format == ExportFormat.MARKDOWN
        val sb = StringBuilder()
        if (isMd) {
            sb.appendLine("# XR Multi-Agent Operational Report")
            sb.appendLine("_Generated: ${timestamp}_")
            sb.appendLine()
            sb.appendLine("## Agents")
        } else {
            sb.appendLine("XR MULTI-AGENT OPERATIONAL REPORT")
            sb.appendLine("Generated: $timestamp")
            sb.appendLine()
            sb.appendLine("AGENTS")
        }
        AgentRegistry.all.forEach { role ->
            val mode = if (state.isSilent(role)) "Local / Silent" else "Active Lead"
            val count = state.taskCountFor(role)
            sb.appendLine("- ${role.title} (${role.code}): $mode | Active tasks: $count")
        }

        sb.appendLine()
        sb.appendLine(if (isMd) "## Task Queue (${state.tasks.size})" else "TASK QUEUE (${state.tasks.size})")
        if (state.tasks.isEmpty()) {
            sb.appendLine("- None")
        } else {
            state.tasks.take(20).forEach { task ->
                sb.appendLine("- [${task.status}] (${task.targetRole}) ${task.title} [${task.priority}]")
            }
        }

        if (state.seoNotes.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine(if (isMd) "## SEO Search Clusters (${state.seoNotes.size})" else "SEO SEARCH CLUSTERS (${state.seoNotes.size})")
            state.seoNotes.forEach { note ->
                sb.appendLine("- ${note.clusterTitle}: ${note.queryDraft}")
            }
        }

        if (state.posItems.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine(if (isMd) "## POS Register Summary" else "POS REGISTER SUMMARY")
            sb.appendLine(buildPosSummaryText(state))
        }

        if (state.mediaQueue.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine(if (isMd) "## Multimedia Queue (${state.mediaQueue.size})" else "MULTIMEDIA QUEUE (${state.mediaQueue.size})")
            state.mediaQueue.forEach { item ->
                sb.appendLine("- [${item.status}] ${item.displayName} (${item.preset})${if (item.tags.isNotBlank()) " #${item.tags}" else ""}")
            }
        }

        if (state.vioTriggers.isNotEmpty()) {
            sb.appendLine()
            sb.appendLine(if (isMd) "## Vio Trigger Rules (${state.vioTriggers.size})" else "VIO TRIGGER RULES (${state.vioTriggers.size})")
            state.vioTriggers.forEach { rule ->
                sb.appendLine("- \"${rule.phrase}\" -> ${rule.targetRole} (${if (rule.enabled) "ON" else "OFF"}, hits: ${rule.hitCount})")
            }
        }

        sb.appendLine()
        sb.appendLine(if (isMd) "## Recent Log Entries (${state.logs.size})" else "RECENT LOG ENTRIES (${state.logs.size})")
        state.logs.take(10).forEach { entry ->
            sb.appendLine("- [${entry.status}] ${entry.role} / ${entry.event}: ${entry.detail}")
        }
        return sb.toString().trim()
    }

    fun buildPosSummaryText(state: MultiAgentUiState): String {
        val sb = StringBuilder()
        state.posItems.forEach { item ->
            val lineTotal = item.unitPriceCents * item.quantity
            sb.appendLine("${item.quantity}x ${item.sku} ${item.label} = ${formatCurrency(lineTotal)}")
        }
        sb.appendLine("Subtotal: ${formatCurrency(state.posSubtotalCents)}")
        sb.appendLine("Tax (${String.format(Locale.US, "%.2f", state.taxRatePercent)}%): ${formatCurrency(state.posTaxCents)}")
        sb.appendLine("Total: ${formatCurrency(state.posGrandTotalCents)}")
        return sb.toString().trim()
    }
}

fun formatCurrency(cents: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    return formatter.format(cents / 100.0)
}
