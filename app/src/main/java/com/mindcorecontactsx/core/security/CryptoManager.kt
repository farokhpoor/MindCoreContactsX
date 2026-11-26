package com.mindcorecontactsx.core.security

import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

object CryptoManager {

    private const val ALGORITHM_AES = "AES"
    private const val TRANSFORMATION_AES_GCM = "AES/GCM/NoPadding"
    private const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val KEY_SIZE_BITS = 256
    private const val GCM_TAG_LENGTH_BITS = 128
    const val GCM_NONCE_LENGTH_BYTES = 12
    const val SALT_LENGTH_BYTES = 16
    private const val PBKDF2_ITERATIONS = 100_000

    private val secureRandom = SecureRandom()

    fun generateSalt(): ByteArray {
        val salt = ByteArray(SALT_LENGTH_BYTES)
        secureRandom.nextBytes(salt)
        return salt
    }

    fun generateNonce(): ByteArray {
        val nonce = ByteArray(GCM_NONCE_LENGTH_BYTES)
        secureRandom.nextBytes(nonce)
        return nonce
    }

    fun deriveKeyFromPassword(password: CharArray, salt: ByteArray): SecretKey {
        val keySpec = PBEKeySpec(password, salt, PBKDF2_ITERATIONS, KEY_SIZE_BITS)
        val factory = SecretKeyFactory.getInstance(KDF_ALGORITHM)
        val keyBytes = factory.generateSecret(keySpec).encoded
        return SecretKeySpec(keyBytes, ALGORITHM_AES)
    }

    /**
     * Encrypts plaintext bytes using AES-256-GCM with provided Key, Nonce, and Optional AAD.
     */
    fun encryptAesGcm(
        plaintext: ByteArray,
        key: SecretKey,
        nonce: ByteArray,
        aad: ByteArray? = null
    ): ByteArray {
        val cipher = Cipher.getInstance(TRANSFORMATION_AES_GCM)
        val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, nonce)
        cipher.init(Cipher.ENCRYPT_MODE, key, gcmSpec)

        aad?.let { cipher.updateAAD(it) }
        return cipher.doFinal(plaintext)
    }

    /**
     * Decrypts ciphertext bytes using AES-256-GCM with provided Key, Nonce, and Optional AAD.
     * Throws SecurityException if password/key is wrong or payload is tampered.
     */
    @Throws(SecurityException::class)
    fun decryptAesGcm(
        ciphertext: ByteArray,
        key: SecretKey,
        nonce: ByteArray,
        aad: ByteArray? = null
    ): ByteArray {
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION_AES_GCM)
            val gcmSpec = GCMParameterSpec(GCM_TAG_LENGTH_BITS, nonce)
            cipher.init(Cipher.DECRYPT_MODE, key, gcmSpec)

            aad?.let { cipher.updateAAD(it) }
            cipher.doFinal(ciphertext)
        } catch (e: Exception) {
            throw SecurityException("Decryption failed: Tampered payload or wrong password", e)
        }
    }

    fun bytesToHex(bytes: ByteArray): String {
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hexToBytes(hex: String): ByteArray {
        val result = ByteArray(hex.length / 2)
        for (i in result.indices) {
            val index = i * 2
            result[i] = hex.substring(index, index + 2).toInt(16).toByte()
        }
        return result
    }
}
