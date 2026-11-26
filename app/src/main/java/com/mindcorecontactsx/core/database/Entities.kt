package com.mindcorecontactsx.core.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.model.ContactField
import com.mindcorecontactsx.core.model.ContactMimeTypes
import java.util.UUID

@Entity(tableName = "contacts")
data class ContactEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val notes: String = "",
    val displayName: String = name,
    val normalizedName: String = (displayName.ifBlank { name }).lowercase(),
    val updatedAt: Long = System.currentTimeMillis(),
    val stale: Int = 0
)

fun Contact.toEntity(): ContactEntity {
    val resolvedName = effectiveName
    return ContactEntity(
        id = id,
        name = resolvedName,
        phone = primaryPhone ?: "",
        email = primaryEmail ?: "",
        notes = resolvedNotes,
        displayName = displayName.ifBlank { resolvedName },
        normalizedName = normalizedName,
        updatedAt = updatedAt,
        stale = if (isStale) 1 else 0
    )
}

fun ContactEntity.toDomain(extraFields: List<ContactField> = emptyList()): Contact {
    val resolvedName = name.ifBlank { displayName }
    val combinedFields = extraFields.toMutableList()
    if (phone.isNotBlank() && combinedFields.none { it.mimeType == ContactMimeTypes.PHONE }) {
        combinedFields.add(
            ContactField(
                contactId = id,
                mimeType = ContactMimeTypes.PHONE,
                rawValue = phone,
                isPrimary = true
            )
        )
    }
    if (email.isNotBlank() && combinedFields.none { it.mimeType == ContactMimeTypes.EMAIL }) {
        combinedFields.add(
            ContactField(
                contactId = id,
                mimeType = ContactMimeTypes.EMAIL,
                rawValue = email,
                isPrimary = true
            )
        )
    }
    if (notes.isNotBlank() && combinedFields.none { it.mimeType == ContactMimeTypes.NOTE }) {
        combinedFields.add(
            ContactField(
                contactId = id,
                mimeType = ContactMimeTypes.NOTE,
                rawValue = notes
            )
        )
    }
    return Contact(
        name = resolvedName,
        phone = phone,
        email = email,
        notes = notes,
        id = id,
        displayName = displayName.ifBlank { resolvedName },
        normalizedName = normalizedName,
        fields = combinedFields,
        isStale = stale != 0,
        updatedAt = updatedAt
    )
}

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
