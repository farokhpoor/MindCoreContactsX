package com.mindcorecontactsx.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val displayName: String,
    val normalizedName: String,
    val updatedAt: Long,
    val stale: Int = 0
)

@Entity(tableName = "contact_sources")
data class ContactSourceEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val accountType: String,
    val accountName: String,
    val writable: Int = 1
)

@Entity(
    tableName = "source_links",
    foreignKeys = [
        ForeignKey(
            entity = ContactEntity::class,
            parentColumns = ["id"],
            childColumns = ["contactId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["contactId"])]
)
data class SourceLinkEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val contactId: String,
    val sourceId: String,
    val rawId: Long?,
    val lookupKey: String?,
    val sourceRef: String?,
    val providerVersion: Int = 1,
    val fingerprint: String? = null
)

@Entity(
    tableName = "contact_fields",
    foreignKeys = [
        ForeignKey(
            entity = ContactEntity::class,
            parentColumns = ["id"],
            childColumns = ["contactId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["contactId"]),
        Index(value = ["mimeType", "normalizedValue"])
    ]
)
data class ContactFieldEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val contactId: String,
    val sourceLinkId: String?,
    val mimeType: String,
    val rawValue: String,
    val normalizedValue: String,
    val payloadJson: String?,
    val photoRef: String?
)

@Entity(tableName = "backups")
data class BackupEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val uri: String,
    val sha256: String,
    val formatVersion: Int,
    val status: String,
    val createdAt: Long,
    val verifiedAt: Long?
)

@Entity(tableName = "operation_journal")
data class OperationJournalEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val kind: String,
    val state: String,
    val backupId: String?,
    val planJson: String,
    val progressJson: String?,
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "change_history")
data class ChangeHistoryEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val contactRef: String,
    val operationId: String,
    val beforeJson: String?,
    val afterJson: String?,
    val createdAt: Long
)
