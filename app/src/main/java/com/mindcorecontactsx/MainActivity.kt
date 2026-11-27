package com.mindcorecontactsx

import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mindcorecontactsx.core.designsystem.GlassBorderMint
import com.mindcorecontactsx.core.designsystem.GoldAccent
import com.mindcorecontactsx.core.designsystem.LockScreenOverlay
import com.mindcorecontactsx.core.designsystem.MindCoreContactsXTheme
import com.mindcorecontactsx.core.designsystem.SecuritySettingsSheet
import com.mindcorecontactsx.core.security.AuthMethod
import com.mindcorecontactsx.core.security.BiometricAuthManager
import com.mindcorecontactsx.core.security.BiometricAuthResult
import com.mindcorecontactsx.core.security.BiometricKeystoreManager
import com.mindcorecontactsx.core.security.BiometricStatus
import com.mindcorecontactsx.core.security.SecuritySessionUiState
import com.mindcorecontactsx.core.security.SecuritySessionViewModel
import com.mindcorecontactsx.feature.backup.BackupRestoreScreen
import com.mindcorecontactsx.feature.backup.BackupViewModel
import com.mindcorecontactsx.feature.contacts.ContactDetailScreen
import com.mindcorecontactsx.feature.contacts.ContactListScreen
import com.mindcorecontactsx.feature.contacts.ContactViewModel
import com.mindcorecontactsx.feature.contacts.ContactsScreen
import com.mindcorecontactsx.feature.contacts.ContactsViewModel
import com.mindcorecontactsx.feature.groups.GroupsScreen
import com.mindcorecontactsx.feature.groups.GroupsViewModel
import com.mindcorecontactsx.feature.health.HealthScreen
import com.mindcorecontactsx.feature.health.HealthViewModel
import com.mindcorecontactsx.feature.importexport.ImportExportScreen
import com.mindcorecontactsx.feature.importexport.ImportExportViewModel
import com.mindcorecontactsx.feature.sms.AutoResponderScreen
import com.mindcorecontactsx.feature.sms.AutoResponderViewModel
import com.mindcorecontactsx.feature.sms.SmsComposerScreen
import com.mindcorecontactsx.feature.sms.SmsViewModel
import com.mindcorecontactsx.feature.vault.VaultScreen
import com.mindcorecontactsx.feature.vault.VaultViewModel

class MainActivity : FragmentActivity() {

    private val securityViewModel: SecuritySessionViewModel by viewModels()
    private val contactsViewModel: ContactsViewModel by viewModels()
    private val contactViewModel: ContactViewModel by viewModels {
        ContactViewModel.factory(applicationContext)
    }
    private val healthViewModel: HealthViewModel by viewModels()
    private val groupsViewModel: GroupsViewModel by viewModels()
    private val importExportViewModel: ImportExportViewModel by viewModels()
    private val vaultViewModel: VaultViewModel by viewModels()
    private val backupViewModel: BackupViewModel by viewModels()
    private val smsViewModel: SmsViewModel by viewModels()
    private val autoResponderViewModel: AutoResponderViewModel by viewModels()

    private lateinit var biometricAuthManager: BiometricAuthManager
    private lateinit var appBiometricPrompt: BiometricPrompt
    private var activePromptUsesCryptoBinding: Boolean = false

    companion object {
        private const val KEY_ACTIVE_PROMPT_CRYPTO = "active_prompt_uses_crypto_binding"
    }

    private fun createAppBiometricPrompt(): BiometricPrompt {
        val executor = ContextCompat.getMainExecutor(this)
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                super.onAuthenticationSucceeded(result)
                if (activePromptUsesCryptoBinding) {
                    val unlockedCipher = result.cryptoObject?.cipher
                    if (biometricAuthManager.verifyUnlockedCipher(unlockedCipher)) {
                        securityViewModel.onBiometricAuthResult(
                            BiometricAuthResult.Success(
                                method = AuthMethod.CRYPTO_BIOMETRIC,
                                cryptoCipher = unlockedCipher
                            ),
                            forVault = false
                        )
                    } else {
                        securityViewModel.onBiometricAuthResult(
                            BiometricAuthResult.Error(
                                errorCode = BiometricPrompt.ERROR_UNABLE_TO_PROCESS,
                                message = "تأیید رمزنگاری Keystore ناموفق بود. لطفاً دوباره تلاش کنید."
                            ),
                            forVault = false
                        )
                    }
                } else {
                    securityViewModel.onBiometricAuthResult(
                        BiometricAuthResult.Success(
                            method = AuthMethod.BIOMETRIC_OR_CREDENTIAL,
                            cryptoCipher = result.cryptoObject?.cipher
                        ),
                        forVault = false
                    )
                }
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                super.onAuthenticationError(errorCode, errString)
                when (errorCode) {
                    BiometricPrompt.ERROR_NEGATIVE_BUTTON -> {
                        if (activePromptUsesCryptoBinding && biometricAuthManager.canUseDeviceCredential()) {
                            launchDeviceCredentialFallbackPrompt()
                        } else {
                            securityViewModel.onBiometricAuthResult(
                                BiometricAuthResult.Cancelled,
                                forVault = false
                            )
                        }
                    }

                    BiometricPrompt.ERROR_USER_CANCELED,
                    BiometricPrompt.ERROR_CANCELED -> {
                        securityViewModel.onBiometricAuthResult(
                            BiometricAuthResult.Cancelled,
                            forVault = false
                        )
                    }

                    BiometricPrompt.ERROR_LOCKOUT,
                    BiometricPrompt.ERROR_LOCKOUT_PERMANENT -> {
                        securityViewModel.onBiometricAuthResult(
                            BiometricAuthResult.Error(
                                errorCode = errorCode,
                                message = "تلاش‌های ناموفق بیش از حد مجاز. سنسور بیومتریک موقتاً قفل شد: $errString",
                                isLockout = true
                            ),
                            forVault = false
                        )
                    }

                    else -> {
                        securityViewModel.onBiometricAuthResult(
                            BiometricAuthResult.Error(
                                errorCode = errorCode,
                                message = errString.toString()
                            ),
                            forVault = false
                        )
                    }
                }
            }

            override fun onAuthenticationFailed() {
                super.onAuthenticationFailed()
                securityViewModel.onBiometricAuthResult(
                    BiometricAuthResult.FailedAttempt,
                    forVault = false
                )
            }
        }
        return BiometricPrompt(this, executor, callback)
    }

    private fun launchDeviceCredentialFallbackPrompt() {
        activePromptUsesCryptoBinding = false
        try {
            val promptInfo = biometricAuthManager.buildDeviceCredentialPromptInfo(
                title = "احراز هویت امن",
                subtitle = "ورود به لیست مخاطبین MindCore Contacts X",
                description = "لطفاً اثر انگشت یا رمز/الگوی قفل دستگاه خود را وارد کنید"
            )
            appBiometricPrompt.authenticate(promptInfo)
        } catch (t: Throwable) {
            securityViewModel.onBiometricAuthResult(
                BiometricAuthResult.Error(
                    errorCode = BiometricPrompt.ERROR_UNABLE_TO_PROCESS,
                    message = t.localizedMessage ?: "امکان اجرای پنجره احراز هویت وجود ندارد."
                ),
                forVault = false
            )
        }
    }

    /**
     * Triggers AndroidX [BiometricPrompt] authentication requiring fingerprint/biometric
     * or device credentials (PIN, pattern, or password) before revealing the contact list.
     */
    private fun authenticateBeforeShowingContacts() {
        securityViewModel.refreshBiometricStatus()
        val state = securityViewModel.uiState.value
        val status = state.biometricStatus
        if (!status.canUseSystemPrompt) {
            securityViewModel.onBiometricAuthResult(
                BiometricAuthResult.Error(
                    errorCode = BiometricPrompt.ERROR_NO_BIOMETRICS,
                    message = status.displayLabelFa
                ),
                forVault = false
            )
            return
        }

        if (state.config.useCryptoObjectBinding && status == BiometricStatus.AVAILABLE_STRONG) {
            when (val cipherResult = biometricAuthManager.prepareCryptoObject()) {
                is BiometricKeystoreManager.CipherInitResult.Ready -> {
                    activePromptUsesCryptoBinding = true
                    try {
                        val promptInfo = biometricAuthManager.buildCryptoPromptInfo(
                            title = "احراز هویت امن",
                            subtitle = "ورود به برنامه MindCore Contacts X",
                            description = "برای دسترسی به لیست مخاطبین و داده‌های رمزنگاری‌شده هویت خود را تأیید کنید"
                        )
                        appBiometricPrompt.authenticate(
                            promptInfo,
                            BiometricPrompt.CryptoObject(cipherResult.cipher)
                        )
                        return
                    } catch (_: Throwable) {
                        // Fall through to standard BiometricPrompt with device credentials
                    }
                }

                is BiometricKeystoreManager.CipherInitResult.KeyInvalidated -> {
                    securityViewModel.onBiometricAuthResult(
                        BiometricAuthResult.KeyInvalidated,
                        forVault = false
                    )
                    return
                }

                is BiometricKeystoreManager.CipherInitResult.Unavailable -> Unit
            }
        }

        launchDeviceCredentialFallbackPrompt()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean(KEY_ACTIVE_PROMPT_CRYPTO, activePromptUsesCryptoBinding)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        activePromptUsesCryptoBinding =
            savedInstanceState?.getBoolean(KEY_ACTIVE_PROMPT_CRYPTO, false) ?: false
        biometricAuthManager = BiometricAuthManager(this)
        // Register BiometricPrompt in onCreate so authentication callbacks survive configuration changes
        appBiometricPrompt = createAppBiometricPrompt()

        // Lifecycle-aware background auto-lock & biometric status refresh
        lifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                when (event) {
                    Lifecycle.Event.ON_STOP -> securityViewModel.onAppBackgrounded()
                    Lifecycle.Event.ON_START -> securityViewModel.onAppForegrounded()
                    else -> Unit
                }
            }
        )

        setContent {
            MindCoreContactsXTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val securityState by securityViewModel.uiState.collectAsState()
                    var showSecuritySettings by remember { mutableStateOf(false) }
                    var autoPromptedForCurrentLock by remember { mutableStateOf(false) }
                    var pendingStepUpAction by remember { mutableStateOf<Pair<String, () -> Unit>?>(null) }
                    var stepUpPasscodeInput by remember { mutableStateOf("") }

                    // Enforce FLAG_SECURE when screenshot protection is enabled in security settings
                    LaunchedEffect(securityState.config.preventScreenshots) {
                        if (securityState.config.preventScreenshots) {
                            window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        } else {
                            window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                        }
                    }

                    fun triggerAppBiometricAuth() {
                        authenticateBeforeShowingContacts()
                    }

                    fun triggerVaultBiometricAuth() {
                        securityViewModel.refreshBiometricStatus()
                        if (!securityState.biometricStatus.canUseSystemPrompt) {
                            showSecuritySettings = true
                            return
                        }
                        biometricAuthManager.authenticate(
                            activity = this@MainActivity,
                            title = "بازگشایی صندوق خصوصی",
                            subtitle = "تأیید هویت بیومتریک اختصاصی Private Vault",
                            description = "برای مشاهده مخاطبین مخفی هویت خود را مجدداً تأیید کنید",
                            preferCryptoBinding = securityState.config.useCryptoObjectBinding
                        ) { result ->
                            securityViewModel.onBiometricAuthResult(result, forVault = true)
                        }
                    }

                    fun triggerStepUpBiometricConfirmation(
                        actionSubtitle: String,
                        onConfirmed: () -> Unit
                    ) {
                        if (!securityState.biometricStatus.canUseSystemPrompt) {
                            if (securityState.config.hasFallbackPasscode) {
                                stepUpPasscodeInput = ""
                                pendingStepUpAction = actionSubtitle to onConfirmed
                            } else {
                                Toast.makeText(
                                    this@MainActivity,
                                    "برای حفاظت از بک‌آپ، لطفاً بیومتریک یا رمز پشتیبان را در تنظیمات امنیتی فعال کنید.",
                                    Toast.LENGTH_SHORT
                                ).show()
                                showSecuritySettings = true
                            }
                            return
                        }
                        biometricAuthManager.authenticate(
                            activity = this@MainActivity,
                            title = "تأیید عملیات حساس",
                            subtitle = actionSubtitle,
                            description = "برای ادامه عملیات رمزنگاری/بازیابی، اثر انگشت یا قفل دستگاه را تأیید کنید",
                            preferCryptoBinding = securityState.config.useCryptoObjectBinding
                        ) { result ->
                            when (result) {
                                is BiometricAuthResult.Success -> onConfirmed()
                                is BiometricAuthResult.Error -> {
                                    Toast.makeText(this@MainActivity, result.message, Toast.LENGTH_SHORT).show()
                                }
                                BiometricAuthResult.FailedAttempt -> {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "احراز هویت ناموفق بود",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                BiometricAuthResult.KeyInvalidated -> {
                                    Toast.makeText(
                                        this@MainActivity,
                                        "کلید امنیتی بازنشانی شد؛ لطفاً دوباره تأیید کنید.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                BiometricAuthResult.Cancelled -> Unit
                            }
                        }
                    }

                    fun launchDeviceBiometricEnrollment() {
                        try {
                            startActivity(biometricAuthManager.createEnrollBiometricIntent())
                        } catch (_: Exception) {
                            Toast.makeText(
                                this@MainActivity,
                                "امکان باز کردن صفحه تنظیمات امنیتی سیستم وجود ندارد.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    // Reset prompt flag whenever app unlocks, and auto-trigger prompt once per lock cycle
                    LaunchedEffect(securityState.isUnlocked, securityState.biometricStatus) {
                        if (securityState.isUnlocked) {
                            autoPromptedForCurrentLock = false
                        } else if (
                            !autoPromptedForCurrentLock &&
                            securityState.biometricStatus.canUseSystemPrompt &&
                            !securityState.isLockedOut
                        ) {
                            autoPromptedForCurrentLock = true
                            triggerAppBiometricAuth()
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            // Fail-closed gate: only compose application data screens once unlocked
                            if (securityState.isUnlocked) {
                                MainAppScaffold(
                                    securityState = securityState,
                                    contactsViewModel = contactsViewModel,
                                    contactViewModel = contactViewModel,
                                    healthViewModel = healthViewModel,
                                    groupsViewModel = groupsViewModel,
                                    importExportViewModel = importExportViewModel,
                                    vaultViewModel = vaultViewModel,
                                    backupViewModel = backupViewModel,
                                    smsViewModel = smsViewModel,
                                    autoResponderViewModel = autoResponderViewModel,
                                    onLockClick = { securityViewModel.lockNow() },
                                    onSecuritySettingsClick = { showSecuritySettings = true },
                                    onRequestVaultUnlock = { triggerVaultBiometricAuth() },
                                    onUnlockVaultWithPasscode = { passcode ->
                                        securityViewModel.unlockWithPasscode(passcode, forVault = true)
                                    },
                                    onLockVaultClick = { securityViewModel.lockVault() },
                                    onRequestBackupBiometric = { subtitle, onConfirmed ->
                                        triggerStepUpBiometricConfirmation(subtitle, onConfirmed)
                                    }
                                )

                                pendingStepUpAction?.let { (subtitle, confirmedAction) ->
                                    AlertDialog(
                                        onDismissRequest = {
                                            pendingStepUpAction = null
                                            stepUpPasscodeInput = ""
                                        },
                                        title = { Text("تأیید هویت عملیات حساس", fontWeight = FontWeight.Bold) },
                                        text = {
                                            Column {
                                                Text(subtitle, fontSize = 13.sp)
                                                Spacer(modifier = Modifier.size(12.dp))
                                                OutlinedTextField(
                                                    value = stepUpPasscodeInput,
                                                    onValueChange = { stepUpPasscodeInput = it },
                                                    label = { Text("رمز عبور پشتیبان برنامه") },
                                                    singleLine = true,
                                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                                    visualTransformation = PasswordVisualTransformation()
                                                )
                                            }
                                        },
                                        confirmButton = {
                                            Button(
                                                onClick = {
                                                    val attempt = stepUpPasscodeInput
                                                    stepUpPasscodeInput = ""
                                                    if (securityViewModel.unlockWithPasscode(attempt, forVault = false)) {
                                                        pendingStepUpAction = null
                                                        confirmedAction()
                                                    } else {
                                                        Toast.makeText(
                                                            this@MainActivity,
                                                            "رمز عبور پشتیبان نادرست است",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                }
                                            ) {
                                                Text("تأیید و ادامه", fontWeight = FontWeight.Bold)
                                            }
                                        },
                                        dismissButton = {
                                            TextButton(
                                                onClick = {
                                                    pendingStepUpAction = null
                                                    stepUpPasscodeInput = ""
                                                }
                                            ) {
                                                Text("انصراف")
                                            }
                                        }
                                    )
                                }

                                if (showSecuritySettings) {
                                    SecuritySettingsSheet(
                                        state = securityState,
                                        onDismiss = { showSecuritySettings = false },
                                        onToggleAppLock = { securityViewModel.updateAppLockEnabled(it) },
                                        onToggleCryptoBinding = { securityViewModel.updateCryptoObjectBinding(it) },
                                        onToggleVaultBiometric = { securityViewModel.updateVaultBiometricRequired(it) },
                                        onToggleBackupBiometric = { securityViewModel.updateBackupBiometricRequired(it) },
                                        onTogglePreventScreenshots = { securityViewModel.updatePreventScreenshots(it) },
                                        onSelectAutoLockTimeout = { securityViewModel.updateAutoLockTimeout(it) },
                                        onSetFallbackPasscode = { passcode ->
                                            securityViewModel.setFallbackPasscode(passcode, unlockImmediately = false)
                                        },
                                        onClearFallbackPasscode = { securityViewModel.clearFallbackPasscode() },
                                        onEnrollBiometricClick = { launchDeviceBiometricEnrollment() },
                                        onLockNowClick = { securityViewModel.lockNow() }
                                    )
                                }
                            } else {
                                LockScreenOverlay(
                                    biometricStatus = securityState.biometricStatus,
                                    useCryptoBinding = securityState.config.useCryptoObjectBinding,
                                    hasFallbackPasscode = securityState.config.hasFallbackPasscode,
                                    isLockedOut = securityState.isLockedOut,
                                    errorMessage = securityState.errorMessage,
                                    onAuthenticateClick = { triggerAppBiometricAuth() },
                                    onUnlockWithPasscode = { passcode ->
                                        securityViewModel.unlockWithPasscode(passcode, forVault = false)
                                    },
                                    onCreateFallbackPasscode = { passcode ->
                                        securityViewModel.setFallbackPasscode(passcode, unlockImmediately = true)
                                    },
                                    onEnrollBiometricClick = { launchDeviceBiometricEnrollment() },
                                    onContinueWithoutEnrollment = {
                                        securityViewModel.continueWithoutDeviceEnrollment()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold(
    securityState: SecuritySessionUiState,
    contactsViewModel: ContactsViewModel,
    contactViewModel: ContactViewModel,
    healthViewModel: HealthViewModel,
    groupsViewModel: GroupsViewModel,
    importExportViewModel: ImportExportViewModel,
    vaultViewModel: VaultViewModel,
    backupViewModel: BackupViewModel,
    smsViewModel: SmsViewModel,
    autoResponderViewModel: AutoResponderViewModel,
    onLockClick: () -> Unit,
    onSecuritySettingsClick: () -> Unit,
    onRequestVaultUnlock: () -> Unit,
    onUnlockVaultWithPasscode: (String) -> Unit,
    onLockVaultClick: () -> Unit,
    onRequestBackupBiometric: (String, () -> Unit) -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "contacts"
    val isContactDetailRoute = currentRoute.startsWith("contact_detail/")

    val statusSubtitle = when {
        securityState.isTemporaryUnprotectedSession -> "BIOMETRIC NOT ENROLLED • TAP TO SETUP"
        securityState.isCryptoVerified -> "KEYSTORE BIOMETRIC • VERIFIED"
        securityState.lastAuthMethod == AuthMethod.APP_PASSCODE -> "PASSCODE GUARD • ACTIVE"
        else -> "GUARDIAN MODE • ACTIVE"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            if (!isContactDetailRoute) {
                TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                                .border(1.dp, GlassBorderMint, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = if (securityState.isTemporaryUnprotectedSession) {
                                    GoldAccent
                                } else {
                                    MaterialTheme.colorScheme.primary
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "MindCore Contacts X",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = statusSubtitle,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = if (securityState.isTemporaryUnprotectedSession) {
                                    GoldAccent
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onSecuritySettingsClick) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = "تنظیمات امنیت بیومتریک",
                            tint = if (securityState.isTemporaryUnprotectedSession) {
                                GoldAccent
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                    IconButton(onClick = onLockClick) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "قفل برنامه",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
            }
        },
        bottomBar = {
            if (!isContactDetailRoute) {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                // 1. Contacts Tab
                NavigationBarItem(
                    selected = currentRoute == "contacts",
                    onClick = {
                        if (currentRoute != "contacts") navController.navigate("contacts")
                    },
                    icon = { Icon(Icons.Default.Contacts, contentDescription = null) },
                    label = { Text("مخاطبین", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                // 2. SMS Tab (SMS & AutoResponder)
                NavigationBarItem(
                    selected = currentRoute == "sms" || currentRoute == "autoresponder",
                    onClick = {
                        if (currentRoute != "sms") navController.navigate("sms")
                    },
                    icon = { Icon(Icons.Default.Message, contentDescription = null) },
                    label = { Text("پیامک", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                // 3. Health & Groups Tab
                NavigationBarItem(
                    selected = currentRoute == "health" || currentRoute == "groups",
                    onClick = {
                        if (currentRoute != "health") navController.navigate("health")
                    },
                    icon = { Icon(Icons.Default.AutoFixHigh, contentDescription = null) },
                    label = { Text("پالایش", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                // 4. Vault Tab
                NavigationBarItem(
                    selected = currentRoute == "vault",
                    onClick = {
                        if (currentRoute != "vault") navController.navigate("vault")
                    },
                    icon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    label = { Text("صندوق", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )

                // 5. Backup & Import/Export Tab
                NavigationBarItem(
                    selected = currentRoute == "backup" || currentRoute == "importexport",
                    onClick = {
                        if (currentRoute != "backup") navController.navigate("backup")
                    },
                    icon = { Icon(Icons.Default.Security, contentDescription = null) },
                    label = { Text("پشتیبان", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        selectedTextColor = MaterialTheme.colorScheme.primary,
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "contacts",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("contacts") {
                ContactsScreen(
                    viewModel = contactsViewModel,
                    contactViewModel = contactViewModel,
                    onSendSmsClick = { contact ->
                        smsViewModel.setRecipient(contact.primaryPhone ?: "", contact.displayName)
                        navController.navigate("sms")
                    },
                    onContactClick = { contact ->
                        navController.navigate("contact_detail/${Uri.encode(contact.id)}")
                    }
                )
            }
            composable("local_contacts") {
                ContactListScreen(
                    viewModel = contactViewModel,
                    onSendSmsClick = { contact ->
                        smsViewModel.setRecipient(contact.primaryPhone ?: "", contact.displayName)
                        navController.navigate("sms")
                    },
                    onContactClick = { contact ->
                        navController.navigate("contact_detail/${Uri.encode(contact.id)}")
                    }
                )
            }
            composable(
                route = "contact_detail/{contactId}",
                arguments = listOf(navArgument("contactId") { type = NavType.StringType })
            ) { backStackEntry ->
                val encodedId = backStackEntry.arguments?.getString("contactId").orEmpty()
                val contactId = Uri.decode(encodedId)
                val roomContact by remember(contactId) {
                    contactViewModel.observeContactById(contactId)
                }.collectAsState(initial = null)
                val mergedContact by remember(contactId) {
                    contactsViewModel.observeContactById(contactId)
                }.collectAsState(initial = null)
                val activeContact = roomContact ?: mergedContact
                val isLocalRoom = roomContact != null || contactsViewModel.isPersistedContact(contactId)

                ContactDetailScreen(
                    contact = activeContact,
                    isLocalRoomContact = isLocalRoom,
                    onNavigateBack = { navController.popBackStack() },
                    onSendSmsClick = { contact ->
                        smsViewModel.setRecipient(contact.primaryPhone ?: "", contact.effectiveName)
                        navController.navigate("sms")
                    },
                    onEditContact = if (activeContact != null) {
                        { name, phone, email, notes, photoUri ->
                            contactViewModel.updateContactPreservingMetadata(
                                original = activeContact,
                                name = name,
                                phone = phone,
                                email = email,
                                notes = notes,
                                photoUri = photoUri
                            )
                        }
                    } else null,
                    onPhotoChanged = if (activeContact != null) {
                        { newPhotoUri ->
                            contactViewModel.updateContactPhoto(activeContact, newPhotoUri)
                        }
                    } else null,
                    onDeleteContact = { contactToDelete ->
                        contactsViewModel.deleteContact(contactToDelete)
                        contactViewModel.deleteContact(contactToDelete)
                    }
                )
            }
            composable("sms") {
                SmsComposerScreen(viewModel = smsViewModel)
            }
            composable("autoresponder") {
                AutoResponderScreen(viewModel = autoResponderViewModel)
            }
            composable("health") {
                HealthScreen(viewModel = healthViewModel)
            }
            composable("groups") {
                GroupsScreen(viewModel = groupsViewModel)
            }
            composable("importexport") {
                ImportExportScreen(viewModel = importExportViewModel)
            }
            composable("vault") {
                VaultScreen(
                    viewModel = vaultViewModel,
                    isVaultUnlocked = securityState.isVaultUnlocked,
                    requireBiometricForVault = securityState.config.requireBiometricForVault,
                    canUseBiometricPrompt = securityState.biometricStatus.canUseSystemPrompt,
                    hasFallbackPasscode = securityState.config.hasFallbackPasscode,
                    biometricError = securityState.errorMessage,
                    onRequestVaultUnlock = onRequestVaultUnlock,
                    onUnlockVaultWithPasscode = onUnlockVaultWithPasscode,
                    onOpenSecuritySettings = onSecuritySettingsClick,
                    onLockVaultClick = onLockVaultClick
                )
            }
            composable("backup") {
                BackupRestoreScreen(
                    viewModel = backupViewModel,
                    requireBiometricForBackup = securityState.config.requireBiometricForBackup,
                    onRequestBiometricConfirmation = onRequestBackupBiometric
                )
            }
        }
    }
}
