package com.mindcorecontactsx.core.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface ContactMetadataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertContact(contact: ContactEntity)

    @Update
    suspend fun updateContact(contact: ContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFields(fields: List<ContactFieldEntity>)

    @Query("SELECT * FROM contacts ORDER BY displayName ASC")
    suspend fun getAllContacts(): List<ContactEntity>

    @Query("SELECT * FROM contacts WHERE id = :id")
    suspend fun getContactById(id: String): ContactEntity?

    @Query("SELECT * FROM contact_fields WHERE contactId = :contactId")
    suspend fun getFieldsForContact(contactId: String): List<ContactFieldEntity>

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun deleteContact(id: String)
}

@Dao
interface BackupDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackup(backup: BackupEntity)

    @Query("SELECT * FROM backups ORDER BY createdAt DESC")
    suspend fun getAllBackups(): List<BackupEntity>

    @Query("SELECT * FROM backups WHERE id = :id")
    suspend fun getBackupById(id: String): BackupEntity?
}

@Dao
interface JournalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournal(entry: OperationJournalEntity)

    @Update
    suspend fun updateJournal(entry: OperationJournalEntity)

    @Query("SELECT * FROM operation_journal WHERE state != 'COMPLETED' AND state != 'ROLLED_BACK' ORDER BY createdAt DESC")
    suspend fun getPendingJournalEntries(): List<OperationJournalEntity>

    @Query("SELECT * FROM operation_journal ORDER BY createdAt DESC")
    suspend fun getAllJournalEntries(): List<OperationJournalEntity>
}

@Dao
interface HistoryDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(entry: ChangeHistoryEntity)

    @Query("SELECT * FROM change_history WHERE contactRef = :contactRef ORDER BY createdAt DESC")
    suspend fun getHistoryForContact(contactRef: String): List<ChangeHistoryEntity>
}
