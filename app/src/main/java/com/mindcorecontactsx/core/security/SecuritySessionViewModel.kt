package com.mindcorecontactsx.core.security

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class SecuritySessionUiState(
    val isUnlocked: Boolean = false,
    val isVaultUnlocked: Boolean = false,
    val biometricStatus: BiometricStatus = BiometricStatus.UNSUPPORTED,
    val config: BiometricSecurityConfig = BiometricSecurityConfig(),
    val lastAuthMethod: AuthMethod? = null,
    val isCryptoVerified: Boolean = false,
    val errorMessage: String? = null,
    val isLockedOut: Boolean = false,
    val failedPasscodeAttempts: Int = 0,
    val passcodeCooldownUntilMs: Long = 0L,
    val isTemporaryUnprotectedSession: Boolean = false
)

/**
 * Centralized lifecycle-aware ViewModel governing biometric app lock, Private Vault step-up
 * lock, background auto-lock timers (using monotonic elapsedRealtime), and encrypted fallback
 * passcode verification.
 */
class SecuritySessionViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        const val MAX_PASSCODE_ATTEMPTS = 5
        const val PASSCODE_COOLDOWN_MS = 30_000L

        /**
         * Pure helper for unit testing auto-lock timeout expiration logic.
         */
        fun shouldRelockAfterBackground(
            isAppLockEnabled: Boolean,
            autoLockTimeout: AutoLockTimeout,
            backgroundedAtMs: Long?,
            nowMs: Long
        ): Boolean {
            if (!isAppLockEnabled) return false
            if (autoLockTimeout == AutoLockTimeout.NEVER) return false
            if (backgroundedAtMs == null) return false
            val elapsed = (nowMs - backgroundedAtMs).coerceAtLeast(0L)
            return elapsed >= autoLockTimeout.durationMs
        }
    }

    private val prefsStore = SecurityPreferencesStore(application)
    private val biometricAuthManager = BiometricAuthManager(application)

    private var backgroundedAtElapsedMs: Long? = null

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<SecuritySessionUiState> = _uiState.asStateFlow()

    private fun createInitialState(): SecuritySessionUiState {
        val config = prefsStore.loadConfig()
        val status = biometricAuthManager.getBiometricStatus()
        val unlockedInitially = !config.isAppLockEnabled
        val vaultUnlockedInitially = !config.requireBiometricForVault
        return SecuritySessionUiState(
            isUnlocked = unlockedInitially,
            isVaultUnlocked = vaultUnlockedInitially,
            biometricStatus = status,
            config = config
        )
    }

    fun refreshBiometricStatus() {
        val status = biometricAuthManager.getBiometricStatus()
        val config = prefsStore.loadConfig()
        _uiState.update {
            it.copy(
                biometricStatus = status,
                config = config
            )
        }
    }

    fun onAppBackgrounded() {
        backgroundedAtElapsedMs = SystemClock.elapsedRealtime()
        // Always re-lock Private Vault immediately on backgrounding when vault lock is enabled
        if (_uiState.value.config.requireBiometricForVault) {
            _uiState.update { it.copy(isVaultUnlocked = false) }
        }
    }

    fun onAppForegrounded() {
        refreshBiometricStatus()
        val current = _uiState.value
        val shouldLock = shouldRelockAfterBackground(
            isAppLockEnabled = current.config.isAppLockEnabled,
            autoLockTimeout = current.config.autoLockTimeout,
            backgroundedAtMs = backgroundedAtElapsedMs,
            nowMs = SystemClock.elapsedRealtime()
        )
        backgroundedAtElapsedMs = null

        if (shouldLock) {
            _uiState.update {
                it.copy(
                    isUnlocked = false,
                    isVaultUnlocked = false,
                    errorMessage = null,
                    isTemporaryUnprotectedSession = false
                )
            }
        }
    }

    fun onBiometricAuthResult(result: BiometricAuthResult, forVault: Boolean = false) {
        when (result) {
            is BiometricAuthResult.Success -> {
                _uiState.update { state ->
                    state.copy(
                        isUnlocked = true,
                        isVaultUnlocked = if (forVault) true else state.isVaultUnlocked,
                        lastAuthMethod = result.method,
                        isCryptoVerified = result.method == AuthMethod.CRYPTO_BIOMETRIC,
                        errorMessage = null,
                        isLockedOut = false,
                        failedPasscodeAttempts = 0,
                        isTemporaryUnprotectedSession = false
                    )
                }
            }

            is BiometricAuthResult.Error -> {
                _uiState.update {
                    it.copy(
                        errorMessage = result.message,
                        isLockedOut = result.isLockout
                    )
                }
            }

            BiometricAuthResult.FailedAttempt -> {
                _uiState.update {
                    it.copy(errorMessage = "اثر انگشت یا چهره شناسایی نشد. لطفاً دوباره تلاش کنید.")
                }
            }

            BiometricAuthResult.KeyInvalidated -> {
                _uiState.update {
                    it.copy(
                        errorMessage = "تغییر در اطلاعات بیومتریک دستگاه شناسایی شد. کلید رمزنگاری بازنشانی شد؛ لطفاً دوباره احراز هویت کنید."
                    )
                }
            }

            BiometricAuthResult.Cancelled -> {
                // Keep lock screen active without overwriting an existing lockout warning
            }
        }
    }

    fun unlockWithPasscode(candidate: String, forVault: Boolean = false): Boolean {
        val now = SystemClock.elapsedRealtime()
        val current = _uiState.value
        if (now < current.passcodeCooldownUntilMs) {
            val remainingSec = ((current.passcodeCooldownUntilMs - now) / 1000L).coerceAtLeast(1L)
            _uiState.update {
                it.copy(
                    errorMessage = "تلاش‌های ناموفق زیاد بود. لطفاً $remainingSec ثانیه صبر کنید.",
                    isLockedOut = true
                )
            }
            return false
        }

        val valid = prefsStore.verifyFallbackPasscode(candidate)
        if (valid) {
            _uiState.update { state ->
                state.copy(
                    isUnlocked = true,
                    isVaultUnlocked = if (forVault) true else state.isVaultUnlocked,
                    lastAuthMethod = AuthMethod.APP_PASSCODE,
                    isCryptoVerified = false,
                    errorMessage = null,
                    isLockedOut = false,
                    failedPasscodeAttempts = 0,
                    passcodeCooldownUntilMs = 0L,
                    isTemporaryUnprotectedSession = false
                )
            }
            return true
        } else {
            val attempts = current.failedPasscodeAttempts + 1
            val reachedLimit = attempts >= MAX_PASSCODE_ATTEMPTS
            _uiState.update {
                it.copy(
                    failedPasscodeAttempts = if (reachedLimit) 0 else attempts,
                    passcodeCooldownUntilMs = if (reachedLimit) now + PASSCODE_COOLDOWN_MS else 0L,
                    isLockedOut = reachedLimit,
                    errorMessage = if (reachedLimit) {
                        "۵ تلاش ناموفق ثبت شد. ورود با رمز به مدت ۳۰ ثانیه مسدود شد."
                    } else {
                        "رمز عبور پشتیبان نادرست است ($attempts از $MAX_PASSCODE_ATTEMPTS)."
                    }
                )
            }
            return false
        }
    }

    fun setFallbackPasscode(passcode: String, unlockImmediately: Boolean = false): Boolean {
        if (passcode.length < 4) {
            _uiState.update {
                it.copy(errorMessage = "رمز عبور باید حداقل ۴ کاراکتر باشد.")
            }
            return false
        }
        val saved = prefsStore.saveFallbackPasscode(passcode)
        if (saved) {
            val updatedConfig = _uiState.value.config.copy(hasFallbackPasscode = true)
            prefsStore.saveConfig(updatedConfig)
            _uiState.update { state ->
                state.copy(
                    config = updatedConfig,
                    isUnlocked = if (unlockImmediately) true else state.isUnlocked,
                    lastAuthMethod = if (unlockImmediately) AuthMethod.APP_PASSCODE else state.lastAuthMethod,
                    errorMessage = null,
                    isTemporaryUnprotectedSession = false
                )
            }
        }
        return saved
    }

    fun clearFallbackPasscode() {
        prefsStore.clearFallbackPasscode()
        val updatedConfig = _uiState.value.config.copy(hasFallbackPasscode = false)
        prefsStore.saveConfig(updatedConfig)
        _uiState.update { it.copy(config = updatedConfig) }
    }

    /**
     * Explicit escape hatch ONLY when the device has no biometric/credential enrollment
     * AND no fallback passcode has been configured yet (e.g., fresh Android emulator).
     */
    fun continueWithoutDeviceEnrollment() {
        val current = _uiState.value
        if (!current.biometricStatus.canUseSystemPrompt && !current.config.hasFallbackPasscode) {
            _uiState.update {
                it.copy(
                    isUnlocked = true,
                    isTemporaryUnprotectedSession = true,
                    errorMessage = null
                )
            }
        }
    }

    fun lockNow() {
        _uiState.update {
            it.copy(
                isUnlocked = false,
                isVaultUnlocked = false,
                errorMessage = null
            )
        }
    }

    fun lockVault() {
        _uiState.update { it.copy(isVaultUnlocked = false) }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun updateAppLockEnabled(enabled: Boolean) {
        updateConfig { it.copy(isAppLockEnabled = enabled) }
    }

    fun updateVaultBiometricRequired(required: Boolean) {
        updateConfig { it.copy(requireBiometricForVault = required) }
        if (!required) {
            _uiState.update { it.copy(isVaultUnlocked = true) }
        }
    }

    fun updateBackupBiometricRequired(required: Boolean) {
        updateConfig { it.copy(requireBiometricForBackup = required) }
    }

    fun updateCryptoObjectBinding(enabled: Boolean) {
        updateConfig { it.copy(useCryptoObjectBinding = enabled) }
    }

    fun updatePreventScreenshots(enabled: Boolean) {
        updateConfig { it.copy(preventScreenshots = enabled) }
    }

    fun updateAutoLockTimeout(timeout: AutoLockTimeout) {
        updateConfig { it.copy(autoLockTimeout = timeout) }
    }

    private fun updateConfig(transform: (BiometricSecurityConfig) -> BiometricSecurityConfig) {
        val next = transform(_uiState.value.config)
        prefsStore.saveConfig(next)
        _uiState.update { it.copy(config = next) }
    }
}
