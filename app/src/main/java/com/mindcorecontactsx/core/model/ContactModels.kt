package com.mindcorecontactsx.core.model

import java.util.UUID

/**
 * Account source representing where a contact originates (Google, SIM, Device Local, WhatsApp, Telegram, etc.)
 */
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
 * Individual data field of a contact (e.g. phone number, email address)
 */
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
data class RawContact(
    val rawContactId: Long,
    val accountSource: AccountSource,
    val fields: List<ContactField> = emptyList(),
    val isStarred: Boolean = false,
    val isCustomRingtone: Boolean = false
)

/**
 * Unified contact domain entity in MindCore Contacts X
 */
data class Contact(
    val id: String = UUID.randomUUID().toString(),
    val displayName: String,
    val normalizedName: String = displayName.lowercase(),
    val fields: List<ContactField> = emptyList(),
    val sourceLinks: List<SourceLink> = emptyList(),
    val isStale: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val phoneNumbers: List<ContactField>
        get() = fields.filter { it.mimeType == ContactMimeTypes.PHONE }

    val emailAddresses: List<ContactField>
        get() = fields.filter { it.mimeType == ContactMimeTypes.EMAIL }

    val primaryPhone: String?
        get() = phoneNumbers.firstOrNull { it.isPrimary }?.rawValue
            ?: phoneNumbers.firstOrNull()?.rawValue

    val primaryEmail: String?
        get() = emailAddresses.firstOrNull { it.isPrimary }?.rawValue
            ?: emailAddresses.firstOrNull()?.rawValue
}
