package com.mindcorecontactsx.core.security

import javax.crypto.Cipher

/**
 * Represents the hardware and enrollment status of biometric / device credential
 * authentication on the current Android device.
 */
enum class BiometricStatus {
    AVAILABLE_STRONG,
    AVAILABLE_WEAK_OR_CREDENTIAL,
    NONE_ENROLLED,
    NO_HARDWARE,
    HARDWARE_UNAVAILABLE,
    SECURITY_UPDATE_REQUIRED,
    UNSUPPORTED;

    val canUseSystemPrompt: Boolean
        get() = this == AVAILABLE_STRONG || this == AVAILABLE_WEAK_OR_CREDENTIAL

    val displayLabelFa: String
        get() = when (this) {
            AVAILABLE_STRONG -> "بیومتریک قوی فعال (Keystore AES-256)"
            AVAILABLE_WEAK_OR_CREDENTIAL -> "قفل دستگاه / بیومتریک فعال"
            NONE_ENROLLED -> "اثر انگشت یا قفل دستگاه ثبت نشده است"
            NO_HARDWARE -> "سخت‌افزار بیومتریک یافت نشد"
            HARDWARE_UNAVAILABLE -> "سنسور بیومتریک موقتاً در دسترس نیست"
            SECURITY_UPDATE_REQUIRED -> "نیازمند به‌روزرسانی امنیتی سیستم"
            UNSUPPORTED -> "نسخه سیستم پشتیبانی نمی‌شود"
        }
}

/**
 * Controls how quickly the app re-locks after moving to the background.
 */
enum class AutoLockTimeout(val labelFa: String, val durationMs: Long) {
    IMMEDIATE("فوری", 0L),
    THIRTY_SECONDS("۳۰ ثانیه", 30_000L),
    ONE_MINUTE("۱ دقیقه", 60_000L),
    FIVE_MINUTES("۵ دقیقه", 300_000L),
    NEVER("غیرفعال", Long.MAX_VALUE)
}

/**
 * Indicates how the active user session was authenticated.
 */
enum class AuthMethod(val labelFa: String) {
    CRYPTO_BIOMETRIC("بیومتریک سخت‌افزاری (CryptoObject)"),
    BIOMETRIC_OR_CREDENTIAL("بیومتریک / قفل سیستم"),
    APP_PASSCODE("رمز عبور پشتیبان برنامه")
}

/**
 * Persisted configuration for the biometric security layer.
 */
data class BiometricSecurityConfig(
    val isAppLockEnabled: Boolean = true,
    val requireBiometricForVault: Boolean = true,
    val requireBiometricForBackup: Boolean = true,
    val useCryptoObjectBinding: Boolean = true,
    val preventScreenshots: Boolean = false,
    val autoLockTimeout: AutoLockTimeout = AutoLockTimeout.IMMEDIATE,
    val hasFallbackPasscode: Boolean = false
)

/**
 * Structured result from a BiometricPrompt authentication attempt.
 */
sealed class BiometricAuthResult {
    data class Success(
        val method: AuthMethod,
        val cryptoCipher: Cipher? = null
    ) : BiometricAuthResult()

    data class Error(
        val errorCode: Int,
        val message: String,
        val isLockout: Boolean = false
    ) : BiometricAuthResult()

    data object Cancelled : BiometricAuthResult()
    data object FailedAttempt : BiometricAuthResult()
    data object KeyInvalidated : BiometricAuthResult()
}
