package com.mindcorecontactsx.core.common

import java.text.Normalizer

object RtlUtils {

    /**
     * Normalizes Persian/Arabic text for searching and comparison:
     * - Unifies 'ي' and 'ى' to 'ی'
     * - Unifies 'ك' to 'ک'
     * - Removes Arabic diacritics (Harakat: Fatha, Damma, Kasra, Tanwin, Sukun, Shadda - U+064B..U+0652)
     * - Replaces ZWNJ (U+200C / نیم‌فاصله) with space
     * - Replaces Eastern Arabic-Indic digits (۰-۹ / ٠-٩) with Standard ASCII digits (0-9)
     * - Collapses multiple spaces
     */
    fun normalizePersianText(input: String?): String {
        if (input.isNullOrBlank()) return ""

        var normalized = input
            .replace('ي', 'ی')
            .replace('ى', 'ی')
            .replace('ك', 'ک')
            .replace('إ', 'ا')
            .replace('أ', 'ا')
            .replace('آ', 'ا')
            .replace('ۀ', 'ه')
            .replace('ة', 'ه')
            .replace('\u200C', ' ') // Replace ZWNJ with space

        // Remove Arabic diacritics (Fatha, Damma, Kasra, Tanwin, Sukun, Shadda, Maddah)
        normalized = normalized.replace("[\u064B-\u0652\u0670]".toRegex(), "")

        // Normalize digits
        val digitsMap = mapOf(
            '۰' to '0', '۱' to '1', '۲' to '2', '۳' to '3', '۴' to '4',
            '۵' to '5', '۶' to '6', '۷' to '7', '۸' to '8', '۹' to '9',
            '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
            '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9'
        )

        val sb = StringBuilder()
        for (ch in normalized) {
            val mapped = digitsMap[ch]
            if (mapped != null) {
                sb.append(mapped)
            } else {
                sb.append(ch)
            }
        }

        normalized = sb.toString()

        // Strip combining marks
        normalized = Normalizer.normalize(normalized, Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")

        // Collapse multiple spaces into single space and trim
        return normalized.replace("\\s+".toRegex(), " ").trim().lowercase()
    }
}
