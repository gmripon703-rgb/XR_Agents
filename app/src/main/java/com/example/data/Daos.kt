package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AgentConfigDao {
    @Query("SELECT * FROM agent_configs")
    fun observeAll(): Flow<List<AgentConfigEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(config: AgentConfigEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIfMissing(configs: List<AgentConfigEntity>)
}

@Dao
interface AgentTaskDao {
    @Query("SELECT * FROM agent_tasks ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<AgentTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(task: AgentTaskEntity)

    @Query("UPDATE agent_tasks SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("DELETE FROM agent_tasks WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM agent_tasks WHERE status = 'COMPLETED' OR status = 'REJECTED'")
    suspend fun clearFinished()
}

@Dao
interface SeoNoteDao {
    @Query("SELECT * FROM seo_notes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<SeoNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: SeoNoteEntity)

    @Query("DELETE FROM seo_notes WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface PosLineItemDao {
    @Query("SELECT * FROM pos_line_items ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<PosLineItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PosLineItemEntity)

    @Update
    suspend fun update(item: PosLineItemEntity)

    @Query("DELETE FROM pos_line_items WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("DELETE FROM pos_line_items")
    suspend fun clearAll()
}

@Dao
interface MediaQueueDao {
    @Query("SELECT * FROM media_queue ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<MediaQueueItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MediaQueueItemEntity)

    @Query("DELETE FROM media_queue WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface VioTriggerDao {
    @Query("SELECT * FROM vio_triggers ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<VioTriggerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(trigger: VioTriggerEntity)

    @Query("UPDATE vio_triggers SET hitCount = hitCount + 1 WHERE id = :id")
    suspend fun incrementHit(id: String)

    @Query("UPDATE vio_triggers SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: String, enabled: Boolean)

    @Query("DELETE FROM vio_triggers WHERE id = :id")
    suspend fun deleteById(id: String)
}
