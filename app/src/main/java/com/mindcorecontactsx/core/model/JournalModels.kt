package com.mindcorecontactsx.core.model

import java.util.UUID

/**
 * Operations recorded in the Operation Journal for crash recovery & audit
 */
enum class OperationKind {
    CREATE,
    UPDATE,
    DELETE,
    BULK_MERGE,
    RESTORE
}

enum class OperationState {
    PENDING,
    SNAPSHOT_CREATED,
    MUTATION_IN_PROGRESS,
    COMPLETED,
    FAILED,
    ROLLED_BACK
}

/**
 * Durable operation journal entry for pre-mutation safety and crash recovery
 */
data class OperationJournalEntry(
    val id: String = UUID.randomUUID().toString(),
    val kind: OperationKind,
    val state: OperationState = OperationState.PENDING,
    val backupId: String? = null,
    val planJson: String,
    val progressJson: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

/**
 * Historical snapshot before & after mutation
 */
data class ChangeHistoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val contactRef: String,
    val operationId: String,
    val beforeJson: String?,
    val afterJson: String?,
    val createdAt: Long = System.currentTimeMillis()
)
