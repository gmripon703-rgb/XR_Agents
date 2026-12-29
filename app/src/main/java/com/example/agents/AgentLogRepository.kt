package com.example.agents

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

data class AgentLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val role: String,
    val event: String,
    val detail: String,
    val status: String,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Persists structured JSON dispatch and activity logs directly in internal app storage
 * at `filesDir/agent_logs.json`.
 */
class AgentLogRepository(context: Context) {

    private val logFile = File(context.applicationContext.filesDir, LOG_FILE_NAME)
    private val mutex = Mutex()
    private val _logs = MutableStateFlow<List<AgentLogEntry>>(emptyList())
    val logs: StateFlow<List<AgentLogEntry>> = _logs.asStateFlow()

    val logFilePath: String
        get() = logFile.absolutePath

    suspend fun loadLogs() {
        mutex.withLock {
            val loaded = withContext(Dispatchers.IO) { readFromDisk() }
            _logs.value = loaded
        }
    }

    suspend fun appendLog(
        role: AgentRole,
        event: String,
        detail: String,
        status: String = "OK"
    ): AgentLogEntry {
        val entry = AgentLogEntry(
            role = role.name,
            event = event,
            detail = detail,
            status = status
        )
        mutex.withLock {
            val updated = (listOf(entry) + _logs.value).take(MAX_LOG_ENTRIES)
            withContext(Dispatchers.IO) { writeToDisk(updated) }
            _logs.value = updated
        }
        return entry
    }

    suspend fun clearLogs() {
        mutex.withLock {
            withContext(Dispatchers.IO) {
                if (logFile.exists()) {
                    logFile.writeText("[]")
                }
            }
            _logs.value = emptyList()
        }
    }

    private fun readFromDisk(): List<AgentLogEntry> {
        if (!logFile.exists()) return emptyList()
        return runCatching {
            val text = logFile.readText()
            if (text.isBlank()) return emptyList()
            val array = JSONArray(text)
            buildList(array.length()) {
                for (i in 0 until array.length()) {
                    val obj = array.optJSONObject(i) ?: continue
                    add(
                        AgentLogEntry(
                            id = obj.optString("id", UUID.randomUUID().toString()),
                            role = obj.optString("role", AgentRole.ADMIN.name),
                            event = obj.optString("event", "Log"),
                            detail = obj.optString("detail", ""),
                            status = obj.optString("status", "OK"),
                            timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun writeToDisk(entries: List<AgentLogEntry>) {
        val array = JSONArray()
        entries.forEach { entry ->
            val obj = JSONObject()
                .put("id", entry.id)
                .put("role", entry.role)
                .put("event", entry.event)
                .put("detail", entry.detail)
                .put("status", entry.status)
                .put("timestamp", entry.timestamp)
            array.put(obj)
        }
        val tempFile = File(logFile.parentFile, "$LOG_FILE_NAME.tmp")
        tempFile.writeText(array.toString(2))
        if (!tempFile.renameTo(logFile)) {
            logFile.writeText(array.toString(2))
            tempFile.delete()
        }
    }

    companion object {
        const val LOG_FILE_NAME = "agent_logs.json"
        private const val MAX_LOG_ENTRIES = 200
    }
}
