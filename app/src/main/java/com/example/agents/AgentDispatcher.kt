package com.example.agents

import java.util.UUID

enum class TaskPriority(val label: String) {
    LOW("Low"),
    NORMAL("Normal"),
    HIGH("High");

    companion object {
        fun fromName(name: String): TaskPriority =
            entries.firstOrNull { it.name == name } ?: NORMAL
    }
}

enum class TaskStatus(val label: String) {
    QUEUED("Queued"),
    NEEDS_APPROVAL("Approval"),
    APPROVED("Approved"),
    COMPLETED("Done"),
    REJECTED("Rejected");

    companion object {
        fun fromName(name: String): TaskStatus =
            entries.firstOrNull { it.name == name } ?: QUEUED
    }
}

data class AgentTask(
    val id: String = UUID.randomUUID().toString(),
    val targetRole: AgentRole,
    val title: String,
    val payload: String = "",
    val priority: TaskPriority = TaskPriority.NORMAL,
    val requiresApproval: Boolean = false,
    val status: TaskStatus = if (requiresApproval) TaskStatus.NEEDS_APPROVAL else TaskStatus.QUEUED,
    val source: String = "Manual",
    val createdAt: Long = System.currentTimeMillis()
)

data class AgentResult(
    val taskId: String,
    val role: AgentRole,
    val accepted: Boolean,
    val status: TaskStatus,
    val summary: String,
    val detail: String,
    val timestamp: Long = System.currentTimeMillis()
)

class AgentDispatcher {

    fun dispatch(
        role: AgentRole,
        command: String,
        payload: String = "",
        priority: TaskPriority = TaskPriority.NORMAL,
        requiresApproval: Boolean = false,
        source: String = "Console",
        silentMode: Boolean = role.silentByDefault
    ): Pair<AgentTask, AgentResult> {
        val cleanCommand = command.trim()
        val task = AgentTask(
            targetRole = role,
            title = cleanCommand,
            payload = payload.trim(),
            priority = priority,
            requiresApproval = requiresApproval,
            status = if (requiresApproval) TaskStatus.NEEDS_APPROVAL else TaskStatus.QUEUED,
            source = source
        )

        if (cleanCommand.isEmpty()) {
            val failed = AgentResult(
                taskId = task.id,
                role = role,
                accepted = false,
                status = TaskStatus.REJECTED,
                summary = "Empty command rejected",
                detail = "${role.title} requires a non-empty task command."
            )
            return task.copy(status = TaskStatus.REJECTED) to failed
        }

        val modeLabel = if (silentMode) "Local / Silent" else "Active Lead"
        val handlerDetail = when (role) {
            AgentRole.ADMIN -> if (requiresApproval) {
                "Logged in Admin approval gate ($modeLabel) with ${priority.label} priority."
            } else {
                "Routed under Admin coordination ($modeLabel): \"$cleanCommand\"."
            }
            AgentRole.SEO_SEARCH -> {
                val terms = cleanCommand.split(Regex("\\s+")).filter { it.length > 2 }.take(5)
                "Queued SEO note draft ($modeLabel). Tokens: ${terms.joinToString(", ").ifEmpty { cleanCommand }}."
            }
            AgentRole.POS ->
                "Register task staged ($modeLabel) for SKU/total verification: \"$cleanCommand\"."
            AgentRole.MULTIMEDIA ->
                "Media pipeline task registered ($modeLabel). Ready for Photo Picker asset or preset assignment."
            AgentRole.VIO ->
                "Voice/intent hook evaluated ($modeLabel). Local trigger channel active for \"$cleanCommand\"."
        }

        val result = AgentResult(
            taskId = task.id,
            role = role,
            accepted = true,
            status = task.status,
            summary = if (requiresApproval) "Held for Admin approval" else "Dispatched to ${role.title}",
            detail = handlerDetail
        )
        return task to result
    }
}
