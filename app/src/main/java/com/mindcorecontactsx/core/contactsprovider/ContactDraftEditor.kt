package com.mindcorecontactsx.core.contactsprovider

import com.mindcorecontactsx.core.common.McxResult
import com.mindcorecontactsx.core.common.PhoneUtils
import com.mindcorecontactsx.core.common.RtlUtils
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.model.ContactField
import com.mindcorecontactsx.core.model.ContactMimeTypes
import java.util.UUID

data class ContactDraft(
    val id: String = UUID.randomUUID().toString(),
    var displayName: String = "",
    var primaryPhone: String = "",
    var email: String = "",
    var notes: String = "",
    var photoUri: String? = null,
    var accountSourceId: String = "acc_local_1"
)

object ContactDraftEditor {

    /**
     * Validates a contact draft in memory
     */
    fun validateDraft(draft: ContactDraft): McxResult<ContactDraft> {
        if (draft.displayName.trim().isEmpty()) {
            return McxResult.Error(IllegalArgumentException("نام مخاطب نمی‌تواند خالی باشد"))
        }

        if (draft.primaryPhone.isNotBlank() && PhoneUtils.normalizePhoneNumber(draft.primaryPhone).length < 5) {
            return McxResult.Error(IllegalArgumentException("شماره تلفن وارد شده معتبر نیست"))
        }

        return McxResult.Success(draft)
    }

    /**
     * Converts validated draft into a Contact domain model (In-Memory Draft)
     */
    fun createContactFromDraft(draft: ContactDraft): Contact {
        val fields = mutableListOf<ContactField>()
        val trimmedName = draft.displayName.trim()
        val trimmedPhone = draft.primaryPhone.trim()
        val trimmedEmail = draft.email.trim()
        val trimmedNotes = draft.notes.trim()

        if (trimmedPhone.isNotBlank()) {
            fields.add(
                ContactField(
                    contactId = draft.id,
                    mimeType = ContactMimeTypes.PHONE,
                    rawValue = trimmedPhone,
                    normalizedValue = PhoneUtils.normalizePhoneNumber(trimmedPhone),
                    isPrimary = true
                )
            )
        }

        if (trimmedEmail.isNotBlank()) {
            fields.add(
                ContactField(
                    contactId = draft.id,
                    mimeType = ContactMimeTypes.EMAIL,
                    rawValue = trimmedEmail,
                    normalizedValue = trimmedEmail.lowercase(),
                    isPrimary = true
                )
            )
        }

        if (trimmedNotes.isNotBlank()) {
            fields.add(
                ContactField(
                    contactId = draft.id,
                    mimeType = ContactMimeTypes.NOTE,
                    rawValue = trimmedNotes,
                    normalizedValue = RtlUtils.normalizePersianText(trimmedNotes)
                )
            )
        }

        val trimmedPhotoUri = draft.photoUri?.trim()?.takeIf { it.isNotEmpty() }
        if (trimmedPhotoUri != null) {
            fields.add(
                ContactField(
                    contactId = draft.id,
                    mimeType = ContactMimeTypes.PHOTO,
                    rawValue = trimmedPhotoUri,
                    normalizedValue = trimmedPhotoUri
                )
            )
        }

        return Contact(
            name = trimmedName,
            phone = trimmedPhone,
            email = trimmedEmail,
            notes = trimmedNotes,
            id = draft.id,
            displayName = trimmedName,
            normalizedName = RtlUtils.normalizePersianText(trimmedName),
            fields = fields,
            photoUri = trimmedPhotoUri
        )
    }
}
