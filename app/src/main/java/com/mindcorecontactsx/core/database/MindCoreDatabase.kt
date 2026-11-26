package com.mindcorecontactsx.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ContactEntity::class,
        ContactSourceEntity::class,
        SourceLinkEntity::class,
        ContactFieldEntity::class,
        BackupEntity::class,
        OperationJournalEntity::class,
        ChangeHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MindCoreDatabase : RoomDatabase() {

    abstract fun contactMetadataDao(): ContactMetadataDao
    abstract fun backupDao(): BackupDao
    abstract fun journalDao(): JournalDao
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var INSTANCE: MindCoreDatabase? = null

        fun getInstance(context: Context): MindCoreDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MindCoreDatabase::class.java,
                    "mindcore_contacts_x.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
