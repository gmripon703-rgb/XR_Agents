package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.agents.AgentDispatcher
import com.example.agents.AgentLogRepository
import com.example.agents.AgentRegistry
import com.example.agents.AgentRole
import com.example.agents.TaskPriority
import com.example.agents.TaskStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MultiAgentCoreTest {

    @Test
    fun `agent registry exposes all five roles with correct defaults`() {
        val roles = AgentRegistry.all
        assertEquals(5, roles.size)
        assertFalse(AgentRole.ADMIN.silentByDefault)
        assertTrue(AgentRole.SEO_SEARCH.silentByDefault)
        assertTrue(AgentRole.POS.silentByDefault)
        assertTrue(AgentRole.MULTIMEDIA.silentByDefault)
        assertTrue(AgentRole.VIO.silentByDefault)
    }

    @Test
    fun `dispatcher routes valid command and rejects empty command`() {
        val dispatcher = AgentDispatcher()

        val (validTask, validResult) = dispatcher.dispatch(
            role = AgentRole.POS,
            command = "Check register SKU-01",
            priority = TaskPriority.HIGH,
            requiresApproval = true
        )
        assertTrue(validResult.accepted)
        assertEquals(TaskStatus.NEEDS_APPROVAL, validTask.status)
        assertEquals(AgentRole.POS, validTask.targetRole)

        val (_, rejectedResult) = dispatcher.dispatch(
            role = AgentRole.SEO_SEARCH,
            command = "   "
        )
        assertFalse(rejectedResult.accepted)
        assertEquals(TaskStatus.REJECTED, rejectedResult.status)
    }

    @Test
    fun `log repository persists json entries to filesDir`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = AgentLogRepository(context)
        repo.clearLogs()
        repo.appendLog(AgentRole.ADMIN, "TEST", "Persisted check", "OK")

        val logFile = File(context.filesDir, AgentLogRepository.LOG_FILE_NAME)
        assertTrue("Expected agent_logs.json to exist", logFile.exists())
        val content = logFile.readText()
        assertTrue("Expected JSON log entry in file", content.contains("Persisted check"))

        val reloaded = AgentLogRepository(context)
        reloaded.loadLogs()
        assertEquals(1, reloaded.logs.value.size)
        assertEquals("TEST", reloaded.logs.value.first().event)
    }
}
