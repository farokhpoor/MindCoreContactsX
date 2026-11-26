package com.mindcorecontactsx.core.contactsprovider

import com.mindcorecontactsx.core.common.PhoneUtils
import com.mindcorecontactsx.core.common.RtlUtils
import com.mindcorecontactsx.core.model.Contact

object ContactSearchEngine {

    /**
     * Filters contacts matching the query by:
     * 1. Persian/English normalized display name
     * 2. E.164 or normalized phone number
     * 3. Email addresses
     */
    fun search(contacts: List<Contact>, query: String, selectedAccountId: String? = null): List<Contact> {
        var resultList = contacts

        if (!selectedAccountId.isNullOrBlank()) {
            resultList = resultList.filter { contact ->
                contact.sourceLinks.any { link -> link.sourceId == selectedAccountId }
            }
        }

        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) {
            return resultList
        }

        val normalizedQuery = RtlUtils.normalizePersianText(cleanQuery)
        val normalizedPhoneQuery = PhoneUtils.normalizePhoneNumber(cleanQuery)

        return resultList.filter { contact ->
            val nameMatch = contact.normalizedName.contains(normalizedQuery) ||
                    RtlUtils.normalizePersianText(contact.displayName).contains(normalizedQuery)

            val phoneMatch = if (normalizedPhoneQuery.isNotBlank()) {
                contact.phoneNumbers.any { phoneField ->
                    phoneField.normalizedValue.contains(normalizedPhoneQuery) ||
                            phoneField.rawValue.contains(cleanQuery)
                }
            } else {
                false
            }

            val emailMatch = contact.emailAddresses.any { emailField ->
                emailField.rawValue.lowercase().contains(cleanQuery.lowercase())
            }

            nameMatch || phoneMatch || emailMatch
        }
    }
}
