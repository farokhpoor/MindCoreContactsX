package com.mindcorecontactsx.core.backup

import com.mindcorecontactsx.core.common.McxResult
import com.mindcorecontactsx.core.model.BackupHeader
import com.mindcorecontactsx.core.model.BackupManifest
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.security.CryptoManager
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object BackupEngine {

    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    /**
     * Creates an encrypted .mcxbak binary payload containing contacts
     */
    fun createEncryptedBackup(
        contacts: List<Contact>,
        password: CharArray
    ): McxResult<ByteArray> {
        return try {
            val salt = CryptoManager.generateSalt()
            val nonce = CryptoManager.generateNonce()
            val saltHex = CryptoManager.bytesToHex(salt)
            val nonceHex = CryptoManager.bytesToHex(nonce)

            val header = BackupHeader(
                saltHex = saltHex,
                nonceHex = nonceHex
            )

            val aadString = "${header.magic}|${header.formatVersion}|${header.kdfId}|$saltHex|$nonceHex"
            val aadBytes = aadString.toByteArray(Charsets.UTF_8)

            // Prepare unencrypted inner ZIP archive
            val zipBos = ByteArrayOutputStream()
            ZipOutputStream(zipBos).use { zos ->
                // contacts.json
                val contactsJsonString = json.encodeToString(contacts.map {
                    SerializableContact(
                        id = it.id,
                        displayName = it.effectiveName,
                        normalizedName = it.normalizedName,
                        phones = it.phoneNumbers.map { p -> p.rawValue },
                        emails = it.emailAddresses.map { e -> e.rawValue },
                        notes = it.resolvedNotes
                    )
                })
                zos.putNextEntry(ZipEntry("contacts.json"))
                zos.write(contactsJsonString.toByteArray(Charsets.UTF_8))
                zos.closeEntry()

                // manifest.json
                val manifest = BackupManifest(
                    contactCount = contacts.size,
                    rawFieldCount = contacts.sumOf { it.fields.size },
                    sourceCount = contacts.flatMap { it.sourceLinks }.size,
                    checksumSha256 = calculateSha256(contactsJsonString.toByteArray())
                )
                val manifestJsonString = json.encodeToString(manifest)
                zos.putNextEntry(ZipEntry("manifest.json"))
                zos.write(manifestJsonString.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }

            val unencryptedZipBytes = zipBos.toByteArray()

            // Derive key and encrypt payload
            val key = CryptoManager.deriveKeyFromPassword(password, salt)
            val ciphertext = CryptoManager.encryptAesGcm(unencryptedZipBytes, key, nonce, aadBytes)

            // Build final .mcxbak file format: [Header Line \n] + [Ciphertext]
            val outputStream = ByteArrayOutputStream()
            val headerLine = "$aadString\n"
            outputStream.write(headerLine.toByteArray(Charsets.UTF_8))
            outputStream.write(ciphertext)

            McxResult.Success(outputStream.toByteArray())
        } catch (e: Exception) {
            e.printStackTrace()
            McxResult.Error(e, "Backup creation failed: ${e.localizedMessage}")
        }
    }

    fun calculateSha256(data: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val hash = digest.digest(data)
        return CryptoManager.bytesToHex(hash)
    }
}
