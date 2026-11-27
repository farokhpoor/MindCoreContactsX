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
        val queryDigits = normalizedQuery.filter { it.isDigit() }
        val lowerQuery = cleanQuery.lowercase()

        return resultList.filter { contact ->
            val nameMatch =
                contact.normalizedName.contains(normalizedQuery) ||
                    RtlUtils.normalizePersianText(contact.name).contains(normalizedQuery) ||
                    RtlUtils.normalizePersianText(contact.displayName).contains(normalizedQuery)

            val phoneMatch = if (normalizedPhoneQuery.isNotBlank() || queryDigits.isNotEmpty()) {
                val candidatePhones = buildList {
                    if (contact.phone.isNotBlank()) add(contact.phone)
                    contact.phoneNumbers.forEach { field ->
                        if (field.rawValue.isNotBlank()) add(field.rawValue)
                        if (field.normalizedValue.isNotBlank()) add(field.normalizedValue)
                    }
                }
                candidatePhones.any { candidate ->
                    val normalizedCandidate = PhoneUtils.normalizePhoneNumber(candidate)
                    val candidateDigits = RtlUtils.normalizePersianText(candidate).filter { it.isDigit() }
                    (normalizedPhoneQuery.isNotBlank() && normalizedCandidate.contains(normalizedPhoneQuery)) ||
                        (queryDigits.isNotEmpty() && candidateDigits.contains(queryDigits)) ||
                        candidate.contains(cleanQuery, ignoreCase = true)
                }
            } else {
                false
            }

            val emailMatch =
                contact.email.lowercase().contains(lowerQuery) ||
                    contact.emailAddresses.any { emailField ->
                        emailField.rawValue.lowercase().contains(lowerQuery)
                    }

            val notesMatch =
                RtlUtils.normalizePersianText(contact.resolvedNotes).contains(normalizedQuery)

            nameMatch || phoneMatch || emailMatch || notesMatch
        }
    }
}
