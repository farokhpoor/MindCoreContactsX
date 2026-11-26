package com.mindcorecontactsx.core.database

import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.model.OperationJournalEntry
import com.mindcorecontactsx.core.model.OperationKind
import com.mindcorecontactsx.core.model.OperationState
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class OperationJournalRepository(private val db: MindCoreDatabase) {

    private val json = Json { prettyPrint = true }

    suspend fun recordPreMutationSnapshot(
        contactBefore: Contact?,
        kind: OperationKind,
        backupId: String? = null
    ): OperationJournalEntry {
        val entry = OperationJournalEntry(
            id = UUID.randomUUID().toString(),
            kind = kind,
            state = OperationState.SNAPSHOT_CREATED,
            backupId = backupId,
            planJson = json.encodeToString(contactBefore?.displayName ?: "NEW_CONTACT"),
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )

        val entity = OperationJournalEntity(
            id = entry.id,
            kind = entry.kind.name,
            state = entry.state.name,
            backupId = entry.backupId,
            planJson = entry.planJson,
            progressJson = entry.progressJson,
            createdAt = entry.createdAt,
            updatedAt = entry.updatedAt
        )

        db.journalDao().insertJournal(entity)

        if (contactBefore != null) {
            val historyEntity = ChangeHistoryEntity(
                id = UUID.randomUUID().toString(),
                contactRef = contactBefore.id,
                operationId = entry.id,
                beforeJson = json.encodeToString(contactBefore.displayName),
                afterJson = null,
                createdAt = System.currentTimeMillis()
            )
            db.historyDao().insertHistory(historyEntity)
        }

        return entry
    }

    suspend fun markOperationCompleted(journalId: String) {
        val pending = db.journalDao().getAllJournalEntries().find { it.id == journalId }
        if (pending != null) {
            val updated = pending.copy(
                state = OperationState.COMPLETED.name,
                updatedAt = System.currentTimeMillis()
            )
            db.journalDao().updateJournal(updated)
        }
    }
}
