package com.mindcorecontactsx

import com.mindcorecontactsx.core.security.AutoLockTimeout
import com.mindcorecontactsx.core.security.BiometricStatus
import com.mindcorecontactsx.core.security.CryptoManager
import com.mindcorecontactsx.core.security.SecuritySessionViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest

class BiometricSecurityUnitTest {

    @Test
    fun testBiometricStatusPromptCapability() {
        assertTrue(BiometricStatus.AVAILABLE_STRONG.canUseSystemPrompt)
        assertTrue(BiometricStatus.AVAILABLE_WEAK_OR_CREDENTIAL.canUseSystemPrompt)
        assertFalse(BiometricStatus.NONE_ENROLLED.canUseSystemPrompt)
        assertFalse(BiometricStatus.NO_HARDWARE.canUseSystemPrompt)
        assertFalse(BiometricStatus.HARDWARE_UNAVAILABLE.canUseSystemPrompt)
        assertFalse(BiometricStatus.SECURITY_UPDATE_REQUIRED.canUseSystemPrompt)
        assertFalse(BiometricStatus.UNSUPPORTED.canUseSystemPrompt)
    }

    @Test
    fun testAutoLockImmediateTimeoutTriggersRelock() {
        assertTrue(
            SecuritySessionViewModel.shouldRelockAfterBackground(
                isAppLockEnabled = true,
                autoLockTimeout = AutoLockTimeout.IMMEDIATE,
                backgroundedAtMs = 1_000L,
                nowMs = 1_000L
            )
        )
    }

    @Test
    fun testAutoLockThirtySecondTimeoutBoundaries() {
        assertFalse(
            SecuritySessionViewModel.shouldRelockAfterBackground(
                isAppLockEnabled = true,
                autoLockTimeout = AutoLockTimeout.THIRTY_SECONDS,
                backgroundedAtMs = 10_000L,
                nowMs = 39_999L
            )
        )
        assertTrue(
            SecuritySessionViewModel.shouldRelockAfterBackground(
                isAppLockEnabled = true,
                autoLockTimeout = AutoLockTimeout.THIRTY_SECONDS,
                backgroundedAtMs = 10_000L,
                nowMs = 40_000L
            )
        )
    }

    @Test
    fun testAutoLockDisabledOrNeverDoesNotRelock() {
        assertFalse(
            SecuritySessionViewModel.shouldRelockAfterBackground(
                isAppLockEnabled = false,
                autoLockTimeout = AutoLockTimeout.IMMEDIATE,
                backgroundedAtMs = 1_000L,
                nowMs = 999_999L
            )
        )
        assertFalse(
            SecuritySessionViewModel.shouldRelockAfterBackground(
                isAppLockEnabled = true,
                autoLockTimeout = AutoLockTimeout.NEVER,
                backgroundedAtMs = 1_000L,
                nowMs = 999_999L
            )
        )
    }

    @Test
    fun testPbkdf2FallbackPasscodeVerificationIsDeterministicAndSalted() {
        val saltA = CryptoManager.generateSalt()
        val saltB = CryptoManager.generateSalt()
        val hashA1 = CryptoManager.deriveKeyFromPassword("2468".toCharArray(), saltA).encoded
        val hashA2 = CryptoManager.deriveKeyFromPassword("2468".toCharArray(), saltA).encoded
        val hashWrong = CryptoManager.deriveKeyFromPassword("1357".toCharArray(), saltA).encoded
        val hashB = CryptoManager.deriveKeyFromPassword("2468".toCharArray(), saltB).encoded

        assertTrue(MessageDigest.isEqual(hashA1, hashA2))
        assertFalse(MessageDigest.isEqual(hashA1, hashWrong))
        assertFalse(MessageDigest.isEqual(hashA1, hashB))
    }
}
