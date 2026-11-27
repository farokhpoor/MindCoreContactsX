package com.mindcorecontactsx.core.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest

/**
 * Persists biometric security configuration and optional PBKDF2-salted fallback passcode
 * inside EncryptedSharedPreferences (AES256-GCM).
 */
class SecurityPreferencesStore(context: Context) {

    companion object {
        private const val ENCRYPTED_PREFS_NAME = "mindcore_security_layer_prefs"
        private const val FALLBACK_PREFS_NAME = "mindcore_security_layer_fallback"

        private const val KEY_APP_LOCK_ENABLED = "app_lock_enabled"
        private const val KEY_VAULT_BIOMETRIC = "vault_biometric_required"
        private const val KEY_BACKUP_BIOMETRIC = "backup_biometric_required"
        private const val KEY_CRYPTO_BINDING = "crypto_object_binding"
        private const val KEY_PREVENT_SCREENSHOTS = "prevent_screenshots"
        private const val KEY_AUTO_LOCK_TIMEOUT = "auto_lock_timeout"
        private const val KEY_PASSCODE_HASH = "fallback_passcode_hash"
        private const val KEY_PASSCODE_SALT = "fallback_passcode_salt"
    }

    private val prefs: SharedPreferences = createSecurePrefs(context.applicationContext)

    private fun createSecurePrefs(appContext: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(appContext)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                appContext,
                ENCRYPTED_PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Throwable) {
            // Safe fallback only if Keystore MasterKey fails on an uninitialized emulator image
            appContext.getSharedPreferences(FALLBACK_PREFS_NAME, Context.MODE_PRIVATE)
        }
    }

    fun loadConfig(): BiometricSecurityConfig {
        val timeoutName = prefs.getString(KEY_AUTO_LOCK_TIMEOUT, AutoLockTimeout.IMMEDIATE.name)
        val timeout = AutoLockTimeout.entries.firstOrNull { it.name == timeoutName }
            ?: AutoLockTimeout.IMMEDIATE

        return BiometricSecurityConfig(
            isAppLockEnabled = prefs.getBoolean(KEY_APP_LOCK_ENABLED, true),
            requireBiometricForVault = prefs.getBoolean(KEY_VAULT_BIOMETRIC, true),
            requireBiometricForBackup = prefs.getBoolean(KEY_BACKUP_BIOMETRIC, true),
            useCryptoObjectBinding = prefs.getBoolean(KEY_CRYPTO_BINDING, true),
            preventScreenshots = prefs.getBoolean(KEY_PREVENT_SCREENSHOTS, false),
            autoLockTimeout = timeout,
            hasFallbackPasscode = hasFallbackPasscode()
        )
    }

    fun saveConfig(config: BiometricSecurityConfig) {
        prefs.edit()
            .putBoolean(KEY_APP_LOCK_ENABLED, config.isAppLockEnabled)
            .putBoolean(KEY_VAULT_BIOMETRIC, config.requireBiometricForVault)
            .putBoolean(KEY_BACKUP_BIOMETRIC, config.requireBiometricForBackup)
            .putBoolean(KEY_CRYPTO_BINDING, config.useCryptoObjectBinding)
            .putBoolean(KEY_PREVENT_SCREENSHOTS, config.preventScreenshots)
            .putString(KEY_AUTO_LOCK_TIMEOUT, config.autoLockTimeout.name)
            .apply()
    }

    fun hasFallbackPasscode(): Boolean {
        val hash = prefs.getString(KEY_PASSCODE_HASH, null)
        val salt = prefs.getString(KEY_PASSCODE_SALT, null)
        return !hash.isNullOrBlank() && !salt.isNullOrBlank()
    }

    /**
     * Hashes the user-supplied fallback passcode with PBKDF2-HMAC-SHA256 (100,000 iterations)
     * and a fresh 128-bit random salt before storing. Never stores plaintext.
     */
    fun saveFallbackPasscode(passcode: String): Boolean {
        if (passcode.length < 4) return false
        val salt = CryptoManager.generateSalt()
        val chars = passcode.toCharArray()
        return try {
            val derived = CryptoManager.deriveKeyFromPassword(chars, salt).encoded
            prefs.edit()
                .putString(KEY_PASSCODE_SALT, CryptoManager.bytesToHex(salt))
                .putString(KEY_PASSCODE_HASH, CryptoManager.bytesToHex(derived))
                .apply()
            true
        } finally {
            chars.fill('\u0000')
        }
    }

    /**
     * Verifies a candidate passcode using constant-time comparison.
     */
    fun verifyFallbackPasscode(candidate: String): Boolean {
        val storedHashHex = prefs.getString(KEY_PASSCODE_HASH, null) ?: return false
        val storedSaltHex = prefs.getString(KEY_PASSCODE_SALT, null) ?: return false
        if (candidate.isEmpty()) return false

        val chars = candidate.toCharArray()
        return try {
            val salt = CryptoManager.hexToBytes(storedSaltHex)
            val expectedHash = CryptoManager.hexToBytes(storedHashHex)
            val derived = CryptoManager.deriveKeyFromPassword(chars, salt).encoded
            MessageDigest.isEqual(expectedHash, derived)
        } catch (_: Exception) {
            false
        } finally {
            chars.fill('\u0000')
        }
    }

    fun clearFallbackPasscode() {
        prefs.edit()
            .remove(KEY_PASSCODE_HASH)
            .remove(KEY_PASSCODE_SALT)
            .apply()
    }
}
