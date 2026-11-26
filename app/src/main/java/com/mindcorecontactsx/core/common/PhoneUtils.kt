package com.mindcorecontactsx.core.common

object PhoneUtils {

    /**
     * Normalizes a phone number to standard E.164 format or clean digits:
     * - Replaces Persian/Arabic digits with ASCII digits
     * - Strips spaces, dashes, parentheses, dots
     * - Converts local Iranian prefix 09... to +989... if default country code is IR
     */
    fun normalizePhoneNumber(phoneNumber: String?, defaultCountryCode: String = "+98"): String {
        if (phoneNumber.isNullOrBlank()) return ""

        // First normalize Persian digits
        val textNormalized = RtlUtils.normalizePersianText(phoneNumber)

        // Remove non-digit characters except leading '+'
        val hasPlus = textNormalized.startsWith("+")
        val digitsOnly = textNormalized.filter { it.isDigit() }

        if (digitsOnly.isEmpty()) return ""

        return when {
            hasPlus -> "+$digitsOnly"
            digitsOnly.startsWith("09") && defaultCountryCode == "+98" -> "+98${digitsOnly.substring(1)}"
            digitsOnly.startsWith("00") -> "+${digitsOnly.substring(2)}"
            else -> digitsOnly
        }
    }
}
