package com.mindcorecontactsx.core.importexport

import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.model.ContactField
import com.mindcorecontactsx.core.model.ContactMimeTypes
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.lang.StringBuilder

object ImportExportEngine {

    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    // Export to VCF (vCard 3.0)
    fun exportToVcf(contacts: List<Contact>): String {
        val sb = StringBuilder()
        for (c in contacts) {
            sb.append("BEGIN:VCARD\n")
            sb.append("VERSION:3.0\n")
            sb.append("FN:${c.displayName}\n")
            sb.append("N:${c.displayName};;;;\n")
            for (phone in c.phoneNumbers) {
                sb.append("TEL;TYPE=CELL:${phone.rawValue}\n")
            }
            for (email in c.emailAddresses) {
                sb.append("EMAIL;TYPE=INTERNET:${email.rawValue}\n")
            }
            sb.append("END:VCARD\n\n")
        }
        return sb.toString()
    }

    // Export to CSV with UTF-8 BOM and Formula Injection protection
    fun exportToCsv(contacts: List<Contact>): String {
        val sb = StringBuilder()
        // UTF-8 BOM
        sb.append("\uFEFF")
        sb.append("DisplayName,PhoneNumber,Email\n")
        for (c in contacts) {
            val safeName = sanitizeCsvField(c.displayName)
            val safePhone = sanitizeCsvField(c.primaryPhone ?: "")
            val safeEmail = sanitizeCsvField(c.primaryEmail ?: "")
            sb.append("\"$safeName\",\"$safePhone\",\"$safeEmail\"\n")
        }
        return sb.toString()
    }

    // Export to JSON
    fun exportToJson(contacts: List<Contact>): String {
        val serializableList = contacts.map { c ->
            mapOf(
                "id" to c.id,
                "displayName" to c.displayName,
                "primaryPhone" to (c.primaryPhone ?: ""),
                "primaryEmail" to (c.primaryEmail ?: "")
            )
        }
        return json.encodeToString(serializableList)
    }

    // Parse VCF
    fun parseVcf(vcfContent: String): List<Contact> {
        val result = mutableListOf<Contact>()
        val cards = vcfContent.split("END:VCARD")
        for (card in cards) {
            if (!card.contains("BEGIN:VCARD")) continue
            var name = "مخاطب جدید"
            val phones = mutableListOf<String>()

            for (line in card.lines()) {
                val trimmed = line.trim()
                when {
                    trimmed.startsWith("FN:", ignoreCase = true) -> {
                        name = trimmed.substringAfter("FN:").trim()
                    }
                    trimmed.startsWith("TEL", ignoreCase = true) -> {
                        val phoneVal = trimmed.substringAfter(":").trim()
                        if (phoneVal.isNotBlank()) phones.add(phoneVal)
                    }
                }
            }

            if (phones.isNotEmpty() || name.isNotBlank()) {
                val contactId = java.util.UUID.randomUUID().toString()
                val fields = phones.map { p ->
                    ContactField(
                        contactId = contactId,
                        mimeType = ContactMimeTypes.PHONE,
                        rawValue = p
                    )
                }
                result.add(Contact(id = contactId, displayName = name, fields = fields))
            }
        }
        return result
    }

    private fun sanitizeCsvField(field: String): String {
        var clean = field.replace("\"", "\"\"")
        // Prevent CSV Formula Injection
        if (clean.startsWith("=") || clean.startsWith("+") || clean.startsWith("-") || clean.startsWith("@")) {
            clean = "'$clean"
        }
        return clean
    }
}
