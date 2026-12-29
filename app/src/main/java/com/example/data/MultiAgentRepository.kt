package com.example.data

import android.content.Context
import com.example.agents.AgentDispatcher
import com.example.agents.AgentLogEntry
import com.example.agents.AgentLogRepository
import com.example.agents.AgentRegistry
import com.example.agents.AgentResult
import com.example.agents.AgentRole
import com.example.agents.TaskPriority
import com.example.agents.TaskStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class MultiAgentRepository(
    context: Context,
    private val database: XrDatabase = XrDatabase.getInstance(context),
    val logRepository: AgentLogRepository = AgentLogRepository(context),
    private val dispatcher: AgentDispatcher = AgentDispatcher()
) {
    val agentConfigs: Flow<List<AgentConfigEntity>> = database.agentConfigDao().observeAll()
    val tasks: Flow<List<AgentTaskEntity>> = database.agentTaskDao().observeAll()
    val seoNotes: Flow<List<SeoNoteEntity>> = database.seoNoteDao().observeAll()
    val posItems: Flow<List<PosLineItemEntity>> = database.posLineItemDao().observeAll()
    val mediaQueue: Flow<List<MediaQueueItemEntity>> = database.mediaQueueDao().observeAll()
    val vioTriggers: Flow<List<VioTriggerEntity>> = database.vioTriggerDao().observeAll()
    val logs: StateFlow<List<AgentLogEntry>> = logRepository.logs
    val logFilePath: String get() = logRepository.logFilePath

    suspend fun initialize() {
        logRepository.loadLogs()
        val defaults = AgentRegistry.all.map { role ->
            AgentConfigEntity(
                roleName = role.name,
                silentMode = role.silentByDefault,
                autoApprove = false
            )
        }
        database.agentConfigDao().insertAllIfMissing(defaults)
        if (logRepository.logs.value.isEmpty()) {
            logRepository.appendLog(
                role = AgentRole.ADMIN,
                event = "BOOT",
                detail = "XR Multi-Agent Console initialized. Admin set to Active Lead; specialist agents Local / Silent.",
                status = "READY"
            )
        }
    }

    suspend fun setAgentSilentMode(role: AgentRole, silentMode: Boolean) {
        database.agentConfigDao().upsert(
            AgentConfigEntity(
                roleName = role.name,
                silentMode = silentMode,
                updatedAt = System.currentTimeMillis()
            )
        )
        val modeText = if (silentMode) "Local / Silent" else "Active Lead"
        logRepository.appendLog(
            role = role,
            event = "MODE",
            detail = "${role.title} switched to $modeText.",
            status = "OK"
        )
    }

    suspend fun dispatchTask(
        role: AgentRole,
        command: String,
        payload: String = "",
        priority: TaskPriority = TaskPriority.NORMAL,
        requiresApproval: Boolean = false,
        source: String = "Console",
        silentMode: Boolean = role.silentByDefault
    ): AgentResult {
        val (task, result) = dispatcher.dispatch(
            role = role,
            command = command,
            payload = payload,
            priority = priority,
            requiresApproval = requiresApproval,
            source = source,
            silentMode = silentMode
        )
        if (result.accepted) {
            database.agentTaskDao().upsert(
                AgentTaskEntity(
                    id = task.id,
                    targetRole = task.targetRole.name,
                    title = task.title,
                    payload = task.payload,
                    priority = task.priority.name,
                    requiresApproval = task.requiresApproval,
                    status = task.status.name,
                    source = task.source,
                    createdAt = task.createdAt
                )
            )
        }
        logRepository.appendLog(
            role = role,
            event = if (requiresApproval) "GATE" else "DISPATCH",
            detail = result.detail,
            status = result.status.name
        )
        return result
    }

    suspend fun updateTaskStatus(task: AgentTaskEntity, newStatus: TaskStatus) {
        database.agentTaskDao().updateStatus(task.id, newStatus.name)
        logRepository.appendLog(
            role = AgentRegistry.fromName(task.targetRole),
            event = newStatus.name,
            detail = "${task.title} → ${newStatus.label}",
            status = newStatus.name
        )
    }

    suspend fun deleteTask(task: AgentTaskEntity) {
        database.agentTaskDao().deleteById(task.id)
        logRepository.appendLog(
            role = AgentRegistry.fromName(task.targetRole),
            event = "REMOVE",
            detail = "Removed task: ${task.title}",
            status = "OK"
        )
    }

    suspend fun clearFinishedTasks() {
        database.agentTaskDao().clearFinished()
        logRepository.appendLog(
            role = AgentRole.ADMIN,
            event = "CLEANUP",
            detail = "Cleared completed and rejected tasks from queue.",
            status = "OK"
        )
    }

    suspend fun addSeoNote(
        clusterTitle: String,
        queryDraft: String,
        serpNote: String,
        routeForApproval: Boolean
    ) {
        var linkedTaskId: String? = null
        if (routeForApproval) {
            val (task, result) = dispatcher.dispatch(
                role = AgentRole.SEO_SEARCH,
                command = "Review SEO cluster: $clusterTitle",
                payload = "Query: $queryDraft\nNotes: $serpNote",
                priority = TaskPriority.NORMAL,
                requiresApproval = true,
                source = "SEO Workspace"
            )
            if (result.accepted) {
                linkedTaskId = task.id
                database.agentTaskDao().upsert(
                    AgentTaskEntity(
                        id = task.id,
                        targetRole = task.targetRole.name,
                        title = task.title,
                        payload = task.payload,
                        priority = task.priority.name,
                        requiresApproval = true,
                        status = TaskStatus.NEEDS_APPROVAL.name,
                        source = task.source,
                        createdAt = task.createdAt
                    )
                )
            }
        }
        database.seoNoteDao().upsert(
            SeoNoteEntity(
                id = UUID.randomUUID().toString(),
                clusterTitle = clusterTitle.trim(),
                queryDraft = queryDraft.trim(),
                serpNote = serpNote.trim(),
                linkedTaskId = linkedTaskId
            )
        )
        logRepository.appendLog(
            role = AgentRole.SEO_SEARCH,
            event = "SEO_NOTE",
            detail = "Saved cluster \"$clusterTitle\"${if (routeForApproval) " (sent to Admin approval)" else ""}.",
            status = if (routeForApproval) "APPROVAL" else "SAVED"
        )
    }

    suspend fun deleteSeoNote(note: SeoNoteEntity) {
        database.seoNoteDao().deleteById(note.id)
    }

    suspend fun addPosItem(
        sku: String,
        label: String,
        quantity: Int,
        unitPriceCents: Long,
        taxable: Boolean
    ) {
        database.posLineItemDao().upsert(
            PosLineItemEntity(
                id = UUID.randomUUID().toString(),
                sku = sku.trim().uppercase(),
                label = label.trim(),
                quantity = quantity.coerceAtLeast(1),
                unitPriceCents = unitPriceCents.coerceAtLeast(0L),
                taxable = taxable
            )
        )
        logRepository.appendLog(
            role = AgentRole.POS,
            event = "SKU_ADD",
            detail = "Added ${quantity}× $label (${sku.trim().uppercase()}) to active register.",
            status = "OK"
        )
    }

    suspend fun updatePosItemQuantity(item: PosLineItemEntity, newQuantity: Int) {
        if (newQuantity <= 0) {
            database.posLineItemDao().deleteById(item.id)
        } else {
            database.posLineItemDao().update(item.copy(quantity = newQuantity))
        }
    }

    suspend fun deletePosItem(item: PosLineItemEntity) {
        database.posLineItemDao().deleteById(item.id)
    }

    suspend fun clearPosRegister() {
        database.posLineItemDao().clearAll()
        logRepository.appendLog(
            role = AgentRole.POS,
            event = "POS_RESET",
            detail = "Cleared active register line items.",
            status = "OK"
        )
    }

    suspend fun addMediaItem(
        uriString: String,
        displayName: String,
        mimeType: String,
        preset: String,
        tags: String
    ) {
        database.mediaQueueDao().upsert(
            MediaQueueItemEntity(
                id = UUID.randomUUID().toString(),
                uriString = uriString,
                displayName = displayName.ifBlank { "Selected Asset" },
                mimeType = mimeType,
                preset = preset,
                tags = tags.trim(),
                status = "QUEUED"
            )
        )
        logRepository.appendLog(
            role = AgentRole.MULTIMEDIA,
            event = "MEDIA_QUEUE",
            detail = "Queued \"$displayName\" with preset $preset.",
            status = "QUEUED"
        )
    }

    suspend fun updateMediaItem(item: MediaQueueItemEntity) {
        database.mediaQueueDao().upsert(item)
    }

    suspend fun deleteMediaItem(item: MediaQueueItemEntity) {
        database.mediaQueueDao().deleteById(item.id)
    }

    suspend fun addVioTrigger(
        phrase: String,
        targetRole: AgentRole,
        actionTemplate: String
    ) {
        database.vioTriggerDao().upsert(
            VioTriggerEntity(
                id = UUID.randomUUID().toString(),
                phrase = phrase.trim(),
                targetRole = targetRole.name,
                actionTemplate = actionTemplate.trim(),
                enabled = true
            )
        )
        logRepository.appendLog(
            role = AgentRole.VIO,
            event = "RULE_ADD",
            detail = "Bound \"$phrase\" → ${targetRole.title}: $actionTemplate",
            status = "ACTIVE"
        )
    }

    suspend fun setVioTriggerEnabled(trigger: VioTriggerEntity, enabled: Boolean) {
        database.vioTriggerDao().setEnabled(trigger.id, enabled)
    }

    suspend fun deleteVioTrigger(trigger: VioTriggerEntity) {
        database.vioTriggerDao().deleteById(trigger.id)
    }

    suspend fun recordVioTriggerHit(trigger: VioTriggerEntity) {
        database.vioTriggerDao().incrementHit(trigger.id)
    }

    suspend fun logExportEvent(format: String) {
        logRepository.appendLog(
            role = AgentRole.ADMIN,
            event = "EXPORT",
            detail = "Generated $format console report for sharing.",
            status = "OK"
        )
    }

    suspend fun clearLogs() {
        logRepository.clearLogs()
        logRepository.appendLog(
            role = AgentRole.ADMIN,
            event = "LOG_RESET",
            detail = "Cleared agent_logs.json history.",
            status = "OK"
        )
    }
}
