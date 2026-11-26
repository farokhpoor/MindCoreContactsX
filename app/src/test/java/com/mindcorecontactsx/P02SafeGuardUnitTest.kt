package com.mindcorecontactsx

import com.mindcorecontactsx.core.backup.BackupEngine
import com.mindcorecontactsx.core.backup.RestoreEngine
import com.mindcorecontactsx.core.common.McxResult
import com.mindcorecontactsx.core.contactsprovider.SafeGuardGate
import com.mindcorecontactsx.fixtures.SyntheticContactFixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class P02SafeGuardUnitTest {

    private val password = "StrongSecretPassword123!".toCharArray()

    @Test
    fun testBackupAndRestoreSuccessRoundtrip() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        val backupResult = BackupEngine.createEncryptedBackup(contacts, password)

        assertTrue(backupResult.isSuccess)
        val backupBytes = backupResult.getOrNull() as? ByteArray
        assertNotNull(backupBytes)
        assertTrue(backupBytes!!.isNotEmpty())

        val restoreResult = RestoreEngine.decryptAndRestoreBackup(backupBytes, password)
        assertTrue(restoreResult.isSuccess)

        @Suppress("UNCHECKED_CAST")
        val restoredContacts = restoreResult.getOrNull() as? List<com.mindcorecontactsx.core.model.Contact>
        assertNotNull(restoredContacts)
        assertEquals(3, restoredContacts!!.size)
        assertEquals("رضا فرخ‌پور", restoredContacts.first().displayName)
    }

    @Test
    fun testDecryptWithWrongPasswordFails() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        val backupResult = BackupEngine.createEncryptedBackup(contacts, password)
        val backupBytes = backupResult.getOrNull() as ByteArray

        val wrongPassword = "WrongPassword999!".toCharArray()
        val restoreResult = RestoreEngine.decryptAndRestoreBackup(backupBytes, wrongPassword)

        assertFalse(restoreResult.isSuccess)
        val errorMessage = (restoreResult as McxResult.Error).message
        assertTrue(errorMessage?.contains("رمز عبور نادرست است") == true)
    }

    @Test
    fun testTamperedBackupFailsGcmAuthentication() {
        val contacts = SyntheticContactFixtures.getSyntheticContacts()
        val backupResult = BackupEngine.createEncryptedBackup(contacts, password)
        val backupBytes = (backupResult.getOrNull() as ByteArray).copyOf()

        // Flip 1 byte in ciphertext
        val tamperIndex = backupBytes.size - 5
        backupBytes[tamperIndex] = (backupBytes[tamperIndex].toInt() xor 0xFF).toByte()

        val restoreResult = RestoreEngine.decryptAndRestoreBackup(backupBytes, password)

        assertFalse(restoreResult.isSuccess)
    }

    @Test
    fun testSafeGuardGateBlocksWriteWithoutBackup() {
        SafeGuardGate.setBackupVerified(false)
        SafeGuardGate.setUserWriteConfirmation(true)

        val canWrite = SafeGuardGate.canPerformWriteOperation()
        assertFalse(canWrite.isSuccess)
    }

    @Test
    fun testSafeGuardGateAllowsWriteOnlyWithBackupAndUserConfirmation() {
        SafeGuardGate.setBackupVerified(true)
        SafeGuardGate.setUserWriteConfirmation(true)

        val canWrite = SafeGuardGate.canPerformWriteOperation()
        assertTrue(canWrite.isSuccess)
    }
}
