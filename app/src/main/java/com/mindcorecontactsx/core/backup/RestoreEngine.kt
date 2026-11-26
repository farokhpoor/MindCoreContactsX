package com.mindcorecontactsx.core.backup

import com.mindcorecontactsx.core.common.McxResult
import com.mindcorecontactsx.core.common.PhoneUtils
import com.mindcorecontactsx.core.common.RtlUtils
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.model.ContactField
import com.mindcorecontactsx.core.model.ContactMimeTypes
import com.mindcorecontactsx.core.security.CryptoManager
import kotlinx.serialization.json.Json
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.util.zip.ZipInputStream

object RestoreEngine {

    private val json = Json { ignoreUnknownKeys = true }
    private const val MAX_UNCOMPRESSED_SIZE_BYTES = 100 * 1024 * 1024 // 100MB Zip Bomb Guard

    /**
     * Decrypts and parses an encrypted .mcxbak file
     */
    fun decryptAndRestoreBackup(
        backupFileBytes: ByteArray,
        password: CharArray
    ): McxResult<List<Contact>> {
        return try {
            // Find header line delimiter '\n'
            val newlineIndex = backupFileBytes.indexOf('\n'.code.toByte())
            if (newlineIndex < 0) {
                return McxResult.Error(IllegalArgumentException("فایل بک‌آپ نامعتبر است (هدر پیدا نشد)"))
            }

            val headerLine = String(backupFileBytes, 0, newlineIndex, Charsets.UTF_8)
            val parts = headerLine.split("|")
            if (parts.size < 5 || parts[0] != "MCXBAK") {
                return McxResult.Error(IllegalArgumentException("فرمت فایل بک‌آپ پشتیبانی نمی‌شود"))
            }

            val saltHex = parts[3]
            val nonceHex = parts[4]

            val salt = CryptoManager.hexToBytes(saltHex)
            val nonce = CryptoManager.hexToBytes(nonceHex)
            val aadBytes = headerLine.toByteArray(Charsets.UTF_8)

            val ciphertext = backupFileBytes.copyOfRange(newlineIndex + 1, backupFileBytes.size)

            val key = CryptoManager.deriveKeyFromPassword(password, salt)

            // Authenticated Decryption with GCM
            val decryptedZipBytes = CryptoManager.decryptAesGcm(ciphertext, key, nonce, aadBytes)

            // Safely unpack ZIP payload
            val contacts = unpackZipSafely(decryptedZipBytes)
            McxResult.Success(contacts)
        } catch (e: SecurityException) {
            McxResult.Error(e, "رمز عبور نادرست است یا فایل دستکاری شده است")
        } catch (e: Exception) {
            McxResult.Error(e, "خطا در بازیابی بک‌آپ: ${e.localizedMessage}")
        }
    }

    private fun unpackZipSafely(zipBytes: ByteArray): List<Contact> {
        var totalExtractedSize = 0
        val extractedFiles = mutableMapOf<String, String>()

        ZipInputStream(ByteArrayInputStream(zipBytes)).use { zis ->
            var entry = zis.nextEntry
            while (entry != null) {
                val entryName = entry.name

                // Path Traversal Security Check
                if (entryName.contains("..")) {
                    throw SecurityException("Path Traversal Attack detected in ZIP entry: $entryName")
                }

                val bos = ByteArrayOutputStream()
                val buffer = ByteArray(4096)
                var len: Int
                while (zis.read(buffer).also { len = it } > 0) {
                    totalExtractedSize += len
                    if (totalExtractedSize > MAX_UNCOMPRESSED_SIZE_BYTES) {
                        throw SecurityException("Zip Bomb detected! Maximum allowed extraction size exceeded.")
                    }
                    bos.write(buffer, 0, len)
                }

                extractedFiles[entryName] = String(bos.toByteArray(), Charsets.UTF_8)
                zis.closeEntry()
                entry = zis.nextEntry
            }
        }

        val contactsJsonString = extractedFiles["contacts.json"]
            ?: throw IllegalArgumentException("فایل contacts.json در بک‌آپ یافت نشد")

        val serializableContacts = json.decodeFromString<List<SerializableContact>>(contactsJsonString)

        return serializableContacts.map { s ->
            val fields = mutableListOf<ContactField>()
            s.phones.forEach { phone ->
                fields.add(
                    ContactField(
                        contactId = s.id,
                        mimeType = ContactMimeTypes.PHONE,
                        rawValue = phone,
                        normalizedValue = PhoneUtils.normalizePhoneNumber(phone)
                    )
                )
            }
            s.emails.forEach { email ->
                fields.add(
                    ContactField(
                        contactId = s.id,
                        mimeType = ContactMimeTypes.EMAIL,
                        rawValue = email,
                        normalizedValue = email.trim().lowercase()
                    )
                )
            }

            if (s.notes.isNotBlank()) {
                fields.add(
                    ContactField(
                        contactId = s.id,
                        mimeType = ContactMimeTypes.NOTE,
                        rawValue = s.notes,
                        normalizedValue = RtlUtils.normalizePersianText(s.notes)
                    )
                )
            }

            Contact(
                name = s.displayName,
                phone = s.phones.firstOrNull().orEmpty(),
                email = s.emails.firstOrNull().orEmpty(),
                notes = s.notes,
                id = s.id,
                displayName = s.displayName,
                normalizedName = RtlUtils.normalizePersianText(s.displayName),
                fields = fields
            )
        }
    }
}
