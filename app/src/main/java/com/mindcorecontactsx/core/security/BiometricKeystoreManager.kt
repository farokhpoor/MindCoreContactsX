package com.mindcorecontactsx.core.security

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * Manages an Android Keystore AES-256-GCM key bound to strong biometric authentication
 * for use with androidx.biometric.BiometricPrompt.CryptoObject.
 *
 * The key requires per-use biometric authorization and is automatically invalidated
 * if new biometrics are enrolled on the device.
 */
class BiometricKeystoreManager(
    private val keyAlias: String = DEFAULT_KEY_ALIAS
) {

    companion object {
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val DEFAULT_KEY_ALIAS = "mindcore_biometric_master_key_v1"
        private const val TRANSFORMATION =
            "${KeyProperties.KEY_ALGORITHM_AES}/${KeyProperties.BLOCK_MODE_GCM}/${KeyProperties.ENCRYPTION_PADDING_NONE}"
        private val VERIFICATION_PAYLOAD = "MINDCORE_BIOMETRIC_SESSION_PROOF".toByteArray(StandardCharsets.UTF_8)
    }

    sealed class CipherInitResult {
        data class Ready(val cipher: Cipher) : CipherInitResult()
        data object KeyInvalidated : CipherInitResult()
        data class Unavailable(val reason: String) : CipherInitResult()
    }

    fun hasKey(): Boolean {
        return try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            keyStore.containsAlias(keyAlias)
        } catch (_: Exception) {
            false
        }
    }

    fun deleteKey() {
        try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            if (keyStore.containsAlias(keyAlias)) {
                keyStore.deleteEntry(keyAlias)
            }
        } catch (_: Exception) {
            // Ignore cleanup failure if Keystore is unavailable
        }
    }

    /**
     * Prepares an initialized AES-256-GCM Cipher backed by the biometric-bound Keystore key.
     * The resulting Cipher is wrapped in BiometricPrompt.CryptoObject so Android's TEE/StrongBox
     * gates cryptographic execution behind biometric verification.
     */
    fun getCipherForAuthentication(): CipherInitResult {
        return try {
            val secretKey = getOrCreateSecretKey()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, secretKey)
            CipherInitResult.Ready(cipher)
        } catch (_: KeyPermanentlyInvalidatedException) {
            // New biometric was enrolled or lock screen changed; wipe invalidated key
            deleteKey()
            CipherInitResult.KeyInvalidated
        } catch (e: Exception) {
            CipherInitResult.Unavailable(e.message ?: "Keystore unavailable")
        }
    }

    /**
     * Exercises the unlocked Cipher returned in BiometricPrompt.AuthenticationResult.cryptoObject
     * to verify that hardware/Keystore authorization genuinely occurred.
     */
    fun verifyUnlockedCipher(cipher: Cipher?): Boolean {
        if (cipher == null) return false
        return try {
            val ciphertext = cipher.doFinal(VERIFICATION_PAYLOAD)
            ciphertext != null && ciphertext.isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existingKey = keyStore.getKey(keyAlias, null) as? SecretKey
        if (existingKey != null) {
            return existingKey
        }

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val specBuilder = KeyGenParameterSpec.Builder(
            keyAlias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setKeySize(256)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setUserAuthenticationRequired(true)
            .setInvalidatedByBiometricEnrollment(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // 0 timeout = require fresh strong biometric authentication on every key use
            specBuilder.setUserAuthenticationParameters(0, KeyProperties.AUTH_BIOMETRIC_STRONG)
        } else {
            @Suppress("DEPRECATION")
            specBuilder.setUserAuthenticationValidityDurationSeconds(-1)
        }

        keyGenerator.init(specBuilder.build())
        return keyGenerator.generateKey()
    }
}
