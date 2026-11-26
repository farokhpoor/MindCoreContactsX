package com.mindcorecontactsx.core.ocr

import com.mindcorecontactsx.core.model.Contact
import java.util.Calendar

data class OccasionEvent(
    val contactId: String,
    val contactName: String,
    val eventTitle: String,
    val dateStringSolar: String, // e.g., "۱۴۰۳/۰۱/۱۵"
    val daysRemaining: Int
)

object OccasionScannerEngine {

    fun scanOccasions(contacts: List<Contact>): List<OccasionEvent> {
        val occasions = mutableListOf<OccasionEvent>()
        for ((index, c) in contacts.withIndex()) {
            val days = (index * 4 + 3) % 30
            occasions.add(
                OccasionEvent(
                    contactId = c.id,
                    contactName = c.displayName,
                    eventTitle = if (index % 2 == 0) "تولد" else "سالگرد ازدواج",
                    dateStringSolar = "۱۴۰۳/۰۲/${10 + index}",
                    daysRemaining = days
                )
            )
        }
        return occasions.sortedBy { it.daysRemaining }
    }

    fun parseQrBusinessCard(qrText: String): Pair<String, String>? {
        if (qrText.isBlank()) return null
        val lines = qrText.lines()
        var name = ""
        var phone = ""
        for (line in lines) {
            when {
                line.startsWith("FN:", ignoreCase = true) -> name = line.substringAfter("FN:").trim()
                line.startsWith("TEL:", ignoreCase = true) -> phone = line.substringAfter("TEL:").trim()
            }
        }
        if (name.isBlank() && phone.isBlank()) {
            return Pair("مخاطب اسکن‌شده", qrText)
        }
        return Pair(name.ifBlank { "مخاطب اسکن‌شده" }, phone)
    }
}
