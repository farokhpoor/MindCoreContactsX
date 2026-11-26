package com.mindcorecontactsx.core.model

import kotlinx.serialization.Serializable
import java.util.UUID

/**
 * Portable Backup Header specification (.mcxbak format)
 */
data class BackupHeader(
    val magic: String = MAGIC_HEADER,
    val formatVersion: Int = CURRENT_FORMAT_VERSION,
    val kdfId: String = KDF_ARGON2ID,
    val saltHex: String,
    val nonceHex: String,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val appVersion: String = "0.3.0"
) {
    companion object {
        const val MAGIC_HEADER = "MCXBAK"
        const val CURRENT_FORMAT_VERSION = 1
        const val KDF_ARGON2ID = "Argon2id-PBKDF2"
    }
}

/**
 * Manifest contained inside the encrypted .mcxbak ZIP archive
 */
@Serializable
data class BackupManifest(
    val backupId: String = UUID.randomUUID().toString(),
    val createdAt: Long = System.currentTimeMillis(),
    val contactCount: Int,
    val rawFieldCount: Int,
    val sourceCount: Int,
    val formatVersion: Int = 1,
    val checksumSha256: String
)

/**
 * Backup metadata record stored in Room DB
 */
data class BackupRecord(
    val id: String = UUID.randomUUID().toString(),
    val fileUri: String,
    val sha256Checksum: String,
    val formatVersion: Int = 1,
    val status: BackupStatus = BackupStatus.VALID,
    val createdAt: Long = System.currentTimeMillis(),
    val verifiedAt: Long? = System.currentTimeMillis()
)

enum class BackupStatus {
    CREATING,
    VALID,
    CORRUPTED,
    TAMPERED,
    FAILED
}
