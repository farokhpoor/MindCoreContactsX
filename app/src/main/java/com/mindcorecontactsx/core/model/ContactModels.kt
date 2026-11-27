package com.mindcorecontactsx.core.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Account source representing where a contact originates (Google, SIM, Device Local, WhatsApp, Telegram, etc.)
 */
@Serializable
data class AccountSource(
    val id: String = UUID.randomUUID().toString(),
    val accountName: String,
    val accountType: String,
    val isWritable: Boolean = true
)

/**
 * Supported MIME types for contact data fields
 */
object ContactMimeTypes {
    const val PHONE = "vnd.android.cursor.item/phone_v2"
    const val EMAIL = "vnd.android.cursor.item/email_v2"
    const val STRUCTURED_NAME = "vnd.android.cursor.item/name"
    const val ORGANIZATION = "vnd.android.cursor.item/organization"
    const val ADDRESS = "vnd.android.cursor.item/postal-address_v2"
    const val NOTE = "vnd.android.cursor.item/note"
    const val EVENT = "vnd.android.cursor.item/contact_event"
    const val PHOTO = "vnd.android.cursor.item/photo"
    const val WEBSITE = "vnd.android.cursor.item/website"
    const val CUSTOM = "vnd.android.cursor.item/custom"
}

/**
 * Individual data field of a contact (e.g. phone number, email address, note)
 */
@Serializable
data class ContactField(
    val id: String = UUID.randomUUID().toString(),
    val contactId: String,
    val sourceLinkId: String? = null,
    val mimeType: String,
    val rawValue: String,
    val normalizedValue: String = rawValue,
    val label: String? = null,
    val isPrimary: Boolean = false,
    val payloadJson: String? = null
)

/**
 * Link mapping between internal MCX contact UUID and system ContactsProvider RawContact
 */
@Serializable
data class SourceLink(
    val id: String = UUID.randomUUID().toString(),
    val contactId: String,
    val sourceId: String,
    val rawContactId: Long,
    val lookupKey: String?,
    val providerVersion: Int = 1,
    val fingerprint: String? = null
)

/**
 * Raw contact data snapshot from a specific account source
 */
@Serializable
data class RawContact(
    val rawContactId: Long,
    val accountSource: AccountSource,
    val fields: List<ContactField> = emptyList(),
    val isStarred: Boolean = false,
    val isCustomRingtone: Boolean = false
)

/**
 * Unified, serializable Room Entity Contact data class with first-class fields for
 * [name], [phone], [email], and [notes] to support local SQLite, database, and backup persistence.
 */
@Serializable
@Entity(tableName = "contacts")
data class Contact(
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val notes: String = "",
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val displayName: String = name,
    val normalizedName: String = (displayName.ifBlank { name }).lowercase(),
    val fields: List<ContactField> = emptyList(),
    val sourceLinks: List<SourceLink> = emptyList(),
    val isStale: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val photoUri: String? = null
) {
    val effectiveName: String
        get() = name.ifBlank { displayName }

    val phoneNumbers: List<ContactField>
        get() {
            val fromFields = fields.filter { it.mimeType == ContactMimeTypes.PHONE }
            return if (fromFields.isNotEmpty() || phone.isBlank()) {
                fromFields
            } else {
                listOf(
                    ContactField(
                        contactId = id,
                        mimeType = ContactMimeTypes.PHONE,
                        rawValue = phone,
                        isPrimary = true
                    )
                )
            }
        }

    val emailAddresses: List<ContactField>
        get() {
            val fromFields = fields.filter { it.mimeType == ContactMimeTypes.EMAIL }
            return if (fromFields.isNotEmpty() || email.isBlank()) {
                fromFields
            } else {
                listOf(
                    ContactField(
                        contactId = id,
                        mimeType = ContactMimeTypes.EMAIL,
                        rawValue = email,
                        isPrimary = true
                    )
                )
            }
        }

    val primaryPhone: String?
        get() = phone.ifBlank { null }
            ?: fields.filter { it.mimeType == ContactMimeTypes.PHONE }.firstOrNull { it.isPrimary }?.rawValue
            ?: fields.firstOrNull { it.mimeType == ContactMimeTypes.PHONE }?.rawValue

    val primaryEmail: String?
        get() = email.ifBlank { null }
            ?: fields.filter { it.mimeType == ContactMimeTypes.EMAIL }.firstOrNull { it.isPrimary }?.rawValue
            ?: fields.firstOrNull { it.mimeType == ContactMimeTypes.EMAIL }?.rawValue

    val resolvedNotes: String
        get() = notes.ifBlank {
            fields.firstOrNull { it.mimeType == ContactMimeTypes.NOTE }?.rawValue ?: ""
        }

    val resolvedPhotoUri: String?
        get() = photoUri?.takeIf { it.isNotBlank() }
            ?: fields.firstOrNull { it.mimeType == ContactMimeTypes.PHOTO }?.rawValue?.takeIf { it.isNotBlank() }
}
