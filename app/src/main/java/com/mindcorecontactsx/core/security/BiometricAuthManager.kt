package com.mindcorecontactsx.core.security

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Coordinates AndroidX BiometricPrompt authentication with optional hardware-backed
 * Android Keystore CryptoObject verification (AES-256-GCM) and automatic fallback
 * to device credentials (PIN / pattern / password).
 */
class BiometricAuthManager(
    private val context: Context,
    private val keystoreManager: BiometricKeystoreManager = BiometricKeystoreManager()
) {

    private val biometricManager: BiometricManager
        get() = BiometricManager.from(context)

    private fun deviceCredentialCombinedAuthenticators(): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Authenticators.BIOMETRIC_STRONG or Authenticators.DEVICE_CREDENTIAL
        } else {
            Authenticators.BIOMETRIC_WEAK or Authenticators.DEVICE_CREDENTIAL
        }
    }

    fun getBiometricStatus(): BiometricStatus {
        return try {
            val strongResult = biometricManager.canAuthenticate(Authenticators.BIOMETRIC_STRONG)
            if (strongResult == BiometricManager.BIOMETRIC_SUCCESS) {
                return BiometricStatus.AVAILABLE_STRONG
            }

            val combinedAuthenticators = deviceCredentialCombinedAuthenticators()
            val combinedResult = biometricManager.canAuthenticate(combinedAuthenticators)
            if (combinedResult == BiometricManager.BIOMETRIC_SUCCESS) {
                return BiometricStatus.AVAILABLE_WEAK_OR_CREDENTIAL
            }

            val weakOrCredResult = biometricManager.canAuthenticate(
                Authenticators.BIOMETRIC_WEAK or Authenticators.DEVICE_CREDENTIAL
            )
            if (weakOrCredResult == BiometricManager.BIOMETRIC_SUCCESS) {
                return BiometricStatus.AVAILABLE_WEAK_OR_CREDENTIAL
            }

            when (combinedResult) {
                BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricStatus.NONE_ENROLLED
                BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> BiometricStatus.NO_HARDWARE
                BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> BiometricStatus.HARDWARE_UNAVAILABLE
                BiometricManager.BIOMETRIC_ERROR_SECURITY_UPDATE_REQUIRED -> BiometricStatus.SECURITY_UPDATE_REQUIRED
                else -> BiometricStatus.UNSUPPORTED
            }
        } catch (_: Throwable) {
            BiometricStatus.UNSUPPORTED
        }
    }

    fun canAuthenticate(): Boolean = getBiometricStatus().canUseSystemPrompt

    fun canUseDeviceCredential(): Boolean {
        return try {
            biometricManager.canAuthenticate(Authenticators.DEVICE_CREDENTIAL) ==
                BiometricManager.BIOMETRIC_SUCCESS
        } catch (_: Throwable) {
            false
        }
    }

    fun prepareCryptoObject(): BiometricKeystoreManager.CipherInitResult {
        return keystoreManager.getCipherForAuthentication()
    }

    fun verifyUnlockedCipher(cipher: javax.crypto.Cipher?): Boolean {
        return keystoreManager.verifyUnlockedCipher(cipher)
    }

    fun buildCryptoPromptInfo(
        title: String = "احراز هویت امن",
        subtitle: String = "ورود به برنامه MindCore Contacts X",
        description: String = "برای دسترسی به لیست مخاطبین، اثر انگشت یا چهره خود را تأیید کنید"
    ): BiometricPrompt.PromptInfo {
        val allowCredentialFallback = canUseDeviceCredential()
        return BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setDescription(description)
            .setAllowedAuthenticators(Authenticators.BIOMETRIC_STRONG)
            .setNegativeButtonText(
                if (allowCredentialFallback) "استفاده از رمز دستگاه" else "انصراف"
            )
            .setConfirmationRequired(false)
            .build()
    }

    fun buildDeviceCredentialPromptInfo(
        title: String = "احراز هویت امن",
        subtitle: String = "ورود به برنامه MindCore Contacts X",
        description: String = "برای مشاهده لیست مخاطبین، اثر انگشت یا رمز/الگوی دستگاه را وارد کنید"
    ): BiometricPrompt.PromptInfo {
        val authenticators = if (canUseDeviceCredential()) {
            deviceCredentialCombinedAuthenticators()
        } else {
            Authenticators.BIOMETRIC_WEAK
        }
        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setDescription(description)
            .setAllowedAuthenticators(authenticators)

        if ((authenticators and Authenticators.DEVICE_CREDENTIAL) == 0) {
            builder.setNegativeButtonText("انصراف")
        }
        return builder.build()
    }

    /**
     * Launches an AndroidX BiometricPrompt. When [preferCryptoBinding] is true and strong
     * biometrics are available, binds the prompt to an Android Keystore AES-256-GCM
     * CryptoObject and verifies hardware-backed cryptographic unlock upon success.
     */
    fun authenticate(
        activity: FragmentActivity,
        title: String = "احراز هویت امن",
        subtitle: String = "ورود به برنامه MindCore Contacts X",
        description: String = "برای دسترسی به مخاطبین و داده‌های محافظت‌شده، هویت خود را تأیید کنید",
        preferCryptoBinding: Boolean = true,
        onResult: (BiometricAuthResult) -> Unit
    ) {
        val status = getBiometricStatus()
        if (!status.canUseSystemPrompt) {
            onResult(
                BiometricAuthResult.Error(
                    errorCode = BiometricPrompt.ERROR_NO_BIOMETRICS,
                    message = status.displayLabelFa
                )
            )
            return
        }

        if (preferCryptoBinding && status == BiometricStatus.AVAILABLE_STRONG) {
            when (val cipherResult = keystoreManager.getCipherForAuthentication()) {
                is BiometricKeystoreManager.CipherInitResult.Ready -> {
                    launchCryptoBiometricPrompt(
                        activity = activity,
                        title = title,
                        subtitle = subtitle,
                        description = description,
                        cryptoObject = BiometricPrompt.CryptoObject(cipherResult.cipher),
                        onResult = onResult
                    )
                    return
                }

                is BiometricKeystoreManager.CipherInitResult.KeyInvalidated -> {
                    // Key was permanently invalidated (e.g., new fingerprint enrolled) and wiped.
                    // Inform caller so UI can notify user and re-authenticate cleanly.
                    onResult(BiometricAuthResult.KeyInvalidated)
                    return
                }

                is BiometricKeystoreManager.CipherInitResult.Unavailable -> {
                    // Fall through to standard BiometricPrompt without CryptoObject
                }
            }
        }

        launchStandardPrompt(
            activity = activity,
            title = title,
            subtitle = subtitle,
            description = description,
            onResult = onResult
        )
    }

    private fun launchCryptoBiometricPrompt(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        description: String,
        cryptoObject: BiometricPrompt.CryptoObject,
        onResult: (BiometricAuthResult) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val allowCredentialFallback = canUseDeviceCredential()

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                val unlockedCipher = result.cryptoObject?.cipher
                if (keystoreManager.verifyUnlockedCipher(unlockedCipher)) {
                    onResult(
                        BiometricAuthResult.Success(
                            method = AuthMethod.CRYPTO_BIOMETRIC,
                            cryptoCipher = unlockedCipher
                        )
                    )
                } else {
                    onResult(
                        BiometricAuthResult.Error(
                            errorCode = BiometricPrompt.ERROR_UNABLE_TO_PROCESS,
                            message = "تأیید رمزنگاری Keystore ناموفق بود. لطفاً دوباره تلاش کنید."
                        )
                    )
                }
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                when (errorCode) {
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON -> {
                        if (allowCredentialFallback) {
                            launchStandardPrompt(
                                activity = activity,
                                title = title,
                                subtitle = subtitle,
                                description = "لطفاً رمز عبور یا الگوی دستگاه خود را وارد کنید",
                                onResult = onResult
                            )
                        } else {
                            onResult(BiometricAuthResult.Cancelled)
                        }
                    }

                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_CANCELED -> {
                        onResult(BiometricAuthResult.Cancelled)
                    }

                    BiometricPrompt.ERROR_LOCKOUT,
                    BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> {
                        onResult(
                            BiometricAuthResult.Error(
                                errorCode = errorCode,
                                message = "تلاش‌های ناموفق بیش از حد مجاز. سنسور بیومتریک موقتاً قفل شد: $errString",
                                isLockout = true
                            )
                        )
                    }

                    else -> {
                        onResult(
                            BiometricAuthResult.Error(
                                errorCode = errorCode,
                                message = errString.toString()
                            )
                        )
                    }
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                onResult(BiometricAuthResult.FailedAttempt)
            }
        }

        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setDescription(description)
            .setAllowedAuthenticators(Authenticators.BIOMETRIC_STRONG)
            .setNegativeButtonText(
                if (allowCredentialFallback) "استفاده از رمز دستگاه" else "انصراف"
            )
            .setConfirmationRequired(false)
            .build()

        try {
            val biometricPrompt = BiometricPrompt(activity, executor, callback)
            biometricPrompt.authenticate(promptInfo, cryptoObject)
        } catch (t: Throwable) {
            onResult(
                BiometricAuthResult.Error(
                    errorCode = BiometricPrompt.ERROR_UNABLE_TO_PROCESS,
                    message = t.localizedMessage ?: "امکان اجرای پنجره بیومتریک روی این دستگاه وجود ندارد."
                )
            )
        }
    }

    private fun launchStandardPrompt(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        description: String,
        onResult: (BiometricAuthResult) -> Unit
    ) {
        val executor = ContextCompat.getMainExecutor(activity)
        val authenticators = if (canUseDeviceCredential()) {
            deviceCredentialCombinedAuthenticators()
        } else {
            Authenticators.BIOMETRIC_WEAK
        }

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                onResult(
                    BiometricAuthResult.Success(
                        method = AuthMethod.BIOMETRIC_OR_CREDENTIAL,
                        cryptoCipher = result.cryptoObject?.cipher
                    )
                )
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                when (errorCode) {
                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_CANCELED,
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON -> {
                        onResult(BiometricAuthResult.Cancelled)
                    }

                    BiometricPrompt.ERROR_LOCKOUT,
                    BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> {
                        onResult(
                            BiometricAuthResult.Error(
                                errorCode = errorCode,
                                message = "سنسور بیومتریک به دلیل تلاش‌های ناموفق قفل شد: $errString",
                                isLockout = true
                            )
                        )
                    }

                    else -> {
                        onResult(
                            BiometricAuthResult.Error(
                                errorCode = errorCode,
                                message = errString.toString()
                            )
                        )
                    }
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                onResult(BiometricAuthResult.FailedAttempt)
            }
        }

        val builder = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setDescription(description)
            .setAllowedAuthenticators(authenticators)

        // AndroidX BiometricPrompt forbids setting a negative button when DEVICE_CREDENTIAL is allowed
        if ((authenticators and Authenticators.DEVICE_CREDENTIAL) == 0) {
            builder.setNegativeButtonText("انصراف")
        }

        try {
            val biometricPrompt = BiometricPrompt(activity, executor, callback)
            biometricPrompt.authenticate(builder.build())
        } catch (t: Throwable) {
            onResult(
                BiometricAuthResult.Error(
                    errorCode = BiometricPrompt.ERROR_UNABLE_TO_PROCESS,
                    message = t.localizedMessage ?: "امکان اجرای پنجره احراز هویت روی این دستگاه وجود ندارد."
                )
            )
        }
    }

    /**
     * Backwards-compatible wrapper for callers using simple success/error callbacks.
     */
    fun promptBiometricAuth(
        activity: FragmentActivity,
        title: String = "احراز هویت امن",
        subtitle: String = "ورود به برنامه MindCore Contacts X",
        description: String = "لطفاً اثر انگشت، چهره یا رمز عبور دستگاه خود را وارد کنید",
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        authenticate(
            activity = activity,
            title = title,
            subtitle = subtitle,
            description = description,
            preferCryptoBinding = true
        ) { result ->
            when (result) {
                is BiometricAuthResult.Success -> onSuccess()
                is BiometricAuthResult.Error -> onError(result.message)
                BiometricAuthResult.FailedAttempt -> onError("اثر انگشت یا رمز وارد شده معتبر نیست")
                BiometricAuthResult.KeyInvalidated -> onError("کلید امنیتی به دلیل تغییر بیومتریک دستگاه بازنشانی شد. لطفاً مجدداً احراز هویت کنید.")
                BiometricAuthResult.Cancelled -> Unit
            }
        }
    }

    fun resetKeystoreBinding() {
        keystoreManager.deleteKey()
    }

    /**
     * Creates an Intent to launch Android's biometric enrollment settings screen.
     */
    fun createEnrollBiometricIntent(): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                putExtra(
                    Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                    Authenticators.BIOMETRIC_STRONG or Authenticators.DEVICE_CREDENTIAL
                )
            }
        } else {
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        }
    }
}
