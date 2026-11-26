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

        if (draft.primaryPhone.isNotBlank()) {
            fields.add(
                ContactField(
                    contactId = draft.id,
                    mimeType = ContactMimeTypes.PHONE,
                    rawValue = draft.primaryPhone,
                    normalizedValue = PhoneUtils.normalizePhoneNumber(draft.primaryPhone),
                    isPrimary = true
                )
            )
        }

        if (draft.email.isNotBlank()) {
            fields.add(
                ContactField(
                    contactId = draft.id,
                    mimeType = ContactMimeTypes.EMAIL,
                    rawValue = draft.email,
                    normalizedValue = draft.email.trim().lowercase(),
                    isPrimary = true
                )
            )
        }

        return Contact(
            id = draft.id,
            displayName = draft.displayName.trim(),
            normalizedName = RtlUtils.normalizePersianText(draft.displayName),
            fields = fields
        )
    }
}
