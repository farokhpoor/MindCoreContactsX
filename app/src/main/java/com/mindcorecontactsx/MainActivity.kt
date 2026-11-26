package com.mindcorecontactsx

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mindcorecontactsx.core.designsystem.GlassBorderMint
import com.mindcorecontactsx.core.designsystem.LockScreenOverlay
import com.mindcorecontactsx.core.designsystem.MindCoreContactsXTheme
import com.mindcorecontactsx.core.designsystem.NeonMint
import com.mindcorecontactsx.core.security.BiometricAuthManager
import com.mindcorecontactsx.feature.backup.BackupRestoreScreen
import com.mindcorecontactsx.feature.backup.BackupViewModel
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

    private val contactsViewModel: ContactsViewModel by viewModels()
    private val healthViewModel: HealthViewModel by viewModels()
    private val groupsViewModel: GroupsViewModel by viewModels()
    private val importExportViewModel: ImportExportViewModel by viewModels()
    private val vaultViewModel: VaultViewModel by viewModels()
    private val backupViewModel: BackupViewModel by viewModels()
    private val smsViewModel: SmsViewModel by viewModels()
    private val autoResponderViewModel: AutoResponderViewModel by viewModels()

    private lateinit var biometricAuthManager: BiometricAuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        biometricAuthManager = BiometricAuthManager(this)

        setContent {
            MindCoreContactsXTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    var isUnlocked by remember { mutableStateOf(false) }
                    var authErrorMessage by remember { mutableStateOf<String?>(null) }

                    fun triggerAuth() {
                        if (biometricAuthManager.canAuthenticate()) {
                            biometricAuthManager.promptBiometricAuth(
                                activity = this@MainActivity,
                                onSuccess = {
                                    isUnlocked = true
                                    authErrorMessage = null
                                },
                                onError = { err ->
                                    authErrorMessage = err
                                }
                            )
                        } else {
                            // If biometric/credential isn't set up on device, grant access
                            isUnlocked = true
                        }
                    }

                    LaunchedEffect(Unit) {
                        triggerAuth()
                    }

                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AnimatedVisibility(
                                visible = isUnlocked,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                MainAppScaffold(
                                    contactsViewModel = contactsViewModel,
                                    healthViewModel = healthViewModel,
                                    groupsViewModel = groupsViewModel,
                                    importExportViewModel = importExportViewModel,
                                    vaultViewModel = vaultViewModel,
                                    backupViewModel = backupViewModel,
                                    smsViewModel = smsViewModel,
                                    autoResponderViewModel = autoResponderViewModel,
                                    onLockClick = { isUnlocked = false }
                                )
                            }

                            AnimatedVisibility(
                                visible = !isUnlocked,
                                enter = fadeIn(),
                                exit = fadeOut()
                            ) {
                                LockScreenOverlay(
                                    errorMessage = authErrorMessage,
                                    onAuthenticateClick = { triggerAuth() }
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
    contactsViewModel: ContactsViewModel,
    healthViewModel: HealthViewModel,
    groupsViewModel: GroupsViewModel,
    importExportViewModel: ImportExportViewModel,
    vaultViewModel: VaultViewModel,
    backupViewModel: BackupViewModel,
    smsViewModel: SmsViewModel,
    autoResponderViewModel: AutoResponderViewModel,
    onLockClick: () -> Unit
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: "contacts"

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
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
                                tint = MaterialTheme.colorScheme.primary,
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
                                text = "GUARDIAN MODE • ACTIVE",
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onLockClick) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "قفل برنامه",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            )
        },
        bottomBar = {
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
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "contacts",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("contacts") {
                ContactsScreen(
                    viewModel = contactsViewModel,
                    onSendSmsClick = { contact ->
                        smsViewModel.setRecipient(contact.primaryPhone ?: "", contact.displayName)
                        navController.navigate("sms")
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
                VaultScreen(viewModel = vaultViewModel)
            }
            composable("backup") {
                BackupRestoreScreen(viewModel = backupViewModel)
            }
        }
    }
}
