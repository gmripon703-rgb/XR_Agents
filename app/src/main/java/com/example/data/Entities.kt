package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "agent_configs")
data class AgentConfigEntity(
    @PrimaryKey val roleName: String,
    val silentMode: Boolean,
    val autoApprove: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "agent_tasks")
data class AgentTaskEntity(
    @PrimaryKey val id: String,
    val targetRole: String,
    val title: String,
    val payload: String,
    val priority: String,
    val requiresApproval: Boolean,
    val status: String,
    val source: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "seo_notes")
data class SeoNoteEntity(
    @PrimaryKey val id: String,
    val clusterTitle: String,
    val queryDraft: String,
    val serpNote: String,
    val linkedTaskId: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "pos_line_items")
data class PosLineItemEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val label: String,
    val quantity: Int,
    val unitPriceCents: Long,
    val taxable: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "media_queue")
data class MediaQueueItemEntity(
    @PrimaryKey val id: String,
    val uriString: String,
    val displayName: String,
    val mimeType: String,
    val preset: String,
    val tags: String,
    val status: String = "QUEUED",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "vio_triggers")
data class VioTriggerEntity(
    @PrimaryKey val id: String,
    val phrase: String,
    val targetRole: String,
    val actionTemplate: String,
    val enabled: Boolean = true,
    val hitCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
