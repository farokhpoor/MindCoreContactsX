package com.mindcorecontactsx.core.health

import com.mindcorecontactsx.core.common.PhoneUtils
import com.mindcorecontactsx.core.common.RtlUtils
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.model.ContactMimeTypes

data class DuplicatePair(
    val contact1: Contact,
    val contact2: Contact,
    val reason: String,
    val similarityScore: Float
)

data class HealthReport(
    val score: Int, // 0 to 100
    val totalContacts: Int,
    val unnormalizedNamesCount: Int,
    val unformattedPhonesCount: Int,
    val duplicatePairs: List<DuplicatePair>,
    val missingPhoneCount: Int
)

object HealthEngine {

    fun analyzeHealth(contacts: List<Contact>): HealthReport {
        if (contacts.isEmpty()) {
            return HealthReport(
                score = 100,
                totalContacts = 0,
                unnormalizedNamesCount = 0,
                unformattedPhonesCount = 0,
                duplicatePairs = emptyList(),
                missingPhoneCount = 0
            )
        }

        var unnormalizedNames = 0
        var unformattedPhones = 0
        var missingPhones = 0
        val duplicates = mutableListOf<DuplicatePair>()

        for (i in contacts.indices) {
            val c = contacts[i]
            val normalizedName = RtlUtils.normalizePersianText(c.displayName)
            if (c.displayName != normalizedName) {
                unnormalizedNames++
            }

            if (c.phoneNumbers.isEmpty()) {
                missingPhones++
            } else {
                for (p in c.phoneNumbers) {
                    if (p.rawValue.isNotBlank() && !p.rawValue.startsWith("+")) {
                        unformattedPhones++
                    }
                }
            }

            // Pairwise duplicate detection
            for (j in i + 1 until contacts.size) {
                val c2 = contacts[j]
                val (isDup, reason, score) = checkDuplicate(c, c2)
                if (isDup) {
                    duplicates.add(DuplicatePair(c, c2, reason, score))
                }
            }
        }

        // Calculate health score (100 minus weighted penalties)
        val penaltyNames = (unnormalizedNames * 5).coerceAtMost(25)
        val penaltyPhones = (unformattedPhones * 5).coerceAtMost(25)
        val penaltyDups = (duplicates.size * 10).coerceAtMost(35)
        val penaltyMissing = (missingPhones * 5).coerceAtMost(15)

        val totalPenalty = penaltyNames + penaltyPhones + penaltyDups + penaltyMissing
        val calculatedScore = (100 - totalPenalty).coerceIn(0, 100)

        return HealthReport(
            score = calculatedScore,
            totalContacts = contacts.size,
            unnormalizedNamesCount = unnormalizedNames,
            unformattedPhonesCount = unformattedPhones,
            duplicatePairs = duplicates,
            missingPhoneCount = missingPhones
        )
    }

    private fun checkDuplicate(c1: Contact, c2: Contact): Triple<Boolean, String, Float> {
        // 1. Check matching normalized phone number
        val phones1 = c1.phoneNumbers.map { PhoneUtils.normalizePhoneNumber(it.rawValue) }
        val phones2 = c2.phoneNumbers.map { PhoneUtils.normalizePhoneNumber(it.rawValue) }

        val commonPhones = phones1.intersect(phones2.toSet())
        if (commonPhones.isNotEmpty()) {
            return Triple(true, "شماره تلفن یکسان (${commonPhones.first()})", 0.95f)
        }

        // 2. Check matching Persian name
        val name1 = RtlUtils.normalizePersianText(c1.displayName).trim()
        val name2 = RtlUtils.normalizePersianText(c2.displayName).trim()

        if (name1.length > 2 && name1.equals(name2, ignoreCase = true)) {
            return Triple(true, "نام مخاطب کاملاً یکسان است", 0.90f)
        }

        return Triple(false, "", 0.0f)
    }

    fun sanitizeContact(contact: Contact): Contact {
        val sanitizedName = RtlUtils.normalizePersianText(contact.displayName)
        val updatedFields = contact.fields.map { field ->
            if (field.mimeType == ContactMimeTypes.PHONE) {
                field.copy(
                    normalizedValue = PhoneUtils.normalizePhoneNumber(field.rawValue, "+98")
                )
            } else {
                field
            }
        }
        return contact.copy(
            displayName = sanitizedName,
            normalizedName = sanitizedName.lowercase(),
            fields = updatedFields
        )
    }
}
