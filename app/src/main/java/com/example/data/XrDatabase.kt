package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        AgentConfigEntity::class,
        AgentTaskEntity::class,
        SeoNoteEntity::class,
        PosLineItemEntity::class,
        MediaQueueItemEntity::class,
        VioTriggerEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class XrDatabase : RoomDatabase() {
    abstract fun agentConfigDao(): AgentConfigDao
    abstract fun agentTaskDao(): AgentTaskDao
    abstract fun seoNoteDao(): SeoNoteDao
    abstract fun posLineItemDao(): PosLineItemDao
    abstract fun mediaQueueDao(): MediaQueueDao
    abstract fun vioTriggerDao(): VioTriggerDao

    companion object {
        @Volatile
        private var INSTANCE: XrDatabase? = null

        fun getInstance(context: Context): XrDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    XrDatabase::class.java,
                    "xr_multi_agent.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
