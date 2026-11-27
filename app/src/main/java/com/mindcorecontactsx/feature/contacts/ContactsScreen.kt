package com.mindcorecontactsx.feature.contacts

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Contacts
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.mindcorecontactsx.core.contactsprovider.ContactDraft
import com.mindcorecontactsx.core.designsystem.CyberCyanGradient
import com.mindcorecontactsx.core.designsystem.DarkPrimary
import com.mindcorecontactsx.core.model.Contact
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactsScreen(
    viewModel: ContactsViewModel,
    contactViewModel: ContactViewModel? = null,
    onSendSmsClick: (Contact) -> Unit = {},
    onContactClick: ((Contact) -> Unit)? = null
) {
    val state by viewModel.uiState.collectAsState()
    val allMergedContacts by viewModel.allContacts.collectAsState()
    val roomState = contactViewModel?.uiState?.collectAsState()?.value
    val roomContactIds = remember(roomState?.contacts) {
        roomState?.contacts?.map { it.id }?.toSet().orEmpty()
    }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var selectedContactIdForDetail by remember { mutableStateOf<String?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showLocalRoomOnly by remember { mutableStateOf(false) }

    fun deleteContactWithUndo(contact: Contact) {
        val wasPersisted = contact.id in roomContactIds || viewModel.isPersistedContact(contact.id)
        viewModel.deleteContact(contact)
        if (wasPersisted && contactViewModel != null) {
            contactViewModel.deleteContact(contact)
        }
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val label = contact.effectiveName.ifBlank { "مخاطب" }
            val result = snackbarHostState.showSnackbar(
                message = "«$label» حذف شد",
                actionLabel = "بازگردانی",
                withDismissAction = true,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.restoreContact(contact, wasPersisted = wasPersisted)
            }
        }
    }

    var hasReadPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_CONTACTS
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasReadPermission = isGranted
        if (isGranted) {
            viewModel.loadContacts()
        }
    }

    LaunchedEffect(Unit) {
        if (hasReadPermission) {
            viewModel.loadContacts()
        }
    }

    if (onContactClick == null && selectedContactIdForDetail != null) {
        val activeId = selectedContactIdForDetail!!
        val selected = allMergedContacts.firstOrNull { it.id == activeId }
            ?: state.contacts.firstOrNull { it.id == activeId }
        val isLocal = activeId in roomContactIds || viewModel.isPersistedContact(activeId)
        BackHandler { selectedContactIdForDetail = null }
        ContactDetailScreen(
            contact = selected,
            isLocalRoomContact = isLocal,
            onNavigateBack = { selectedContactIdForDetail = null },
            onSendSmsClick = {
                selectedContactIdForDetail = null
                onSendSmsClick(it)
            },
            onEditContact = if (contactViewModel != null && selected != null) {
                { name, phone, email, notes, photoUri ->
                    contactViewModel.updateContactPreservingMetadata(
                        original = selected,
                        name = name,
                        phone = phone,
                        email = email,
                        notes = notes,
                        photoUri = photoUri
                    )
                }
            } else null,
            onPhotoChanged = if (contactViewModel != null && selected != null) {
                { newPhotoUri ->
                    contactViewModel.updateContactPhoto(selected, newPhotoUri)
                }
            } else null,
            onDeleteContact = { toDelete ->
                val wasPersisted = toDelete.id in roomContactIds || viewModel.isPersistedContact(toDelete.id)
                viewModel.deleteContact(toDelete)
                if (wasPersisted && contactViewModel != null) {
                    contactViewModel.deleteContact(toDelete)
                }
                Toast.makeText(context, "مخاطب حذف شد", Toast.LENGTH_SHORT).show()
            }
        )
        return
    }

    if (showLocalRoomOnly && contactViewModel != null) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = false,
                    onClick = { showLocalRoomOnly = false },
                    label = { Text("همه مخاطبین", fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(16.dp)
                )
                FilterChip(
                    selected = true,
                    onClick = { showLocalRoomOnly = true },
                    label = { Text("پایگاه داده محلی Room (${roomContactIds.size})", fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(16.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )
            }
            ContactListScreen(
                viewModel = contactViewModel,
                onSendSmsClick = onSendSmsClick,
                onContactClick = onContactClick
            )
        }
        return
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "افزودن مخاطب جدید")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Real-time Search TextField at the top of the contact list
            ContactSearchTextField(
                query = state.searchQuery,
                onQueryChange = { query ->
                    viewModel.onSearchQueryChanged(query)
                    contactViewModel?.onSearchQueryChanged(query)
                },
                placeholder = "جست‌وجو بر اساس نام یا شماره تلفن..."
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (contactViewModel != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = true,
                        onClick = { showLocalRoomOnly = false },
                        label = { Text("همه مخاطبین", fontWeight = FontWeight.Bold) },
                        shape = RoundedCornerShape(16.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    )
                    FilterChip(
                        selected = false,
                        onClick = { showLocalRoomOnly = true },
                        label = { Text("پایگاه داده محلی Room (${roomContactIds.size})", fontWeight = FontWeight.Bold) },
                        shape = RoundedCornerShape(16.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
            // Permission Request Banner if not granted
            if (!hasReadPermission) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Contacts,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "دسترسی به مخاطبین واقعی دستگاه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "جهت بارگیری و مدیریت مخاطبین واقعی ذخیره‌شده در این گوشی، مجوز دسترسی را فعال کنید.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { permissionLauncher.launch(Manifest.permission.READ_CONTACTS) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text("اعطای مجوز دسترسی", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Account Filter Chips
            if (state.accounts.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = state.selectedAccountId == null,
                            onClick = { viewModel.onAccountSelected(null) },
                            label = { Text("همه مخاطبین (${state.contacts.size})", fontWeight = FontWeight.Bold) },
                            shape = RoundedCornerShape(16.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                    items(state.accounts) { acc ->
                        val displayAccountName = when {
                            acc.accountType == "com.google" && acc.accountName == "com" -> "اکانت گوگل"
                            acc.accountType == "com.google" -> "گوگل (${acc.accountName})"
                            else -> "${acc.accountName}"
                        }
                        FilterChip(
                            selected = state.selectedAccountId == acc.id,
                            onClick = { viewModel.onAccountSelected(acc.id) },
                            label = { Text(displayAccountName) },
                            shape = RoundedCornerShape(16.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Loading or Empty or Contacts List
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }
                state.contacts.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = when {
                                    state.searchQuery.isNotBlank() -> "مخاطبی مطابق با «${state.searchQuery}» یافت نشد."
                                    hasReadPermission -> "هیچ مخاطبی در دستگاه یافت نشد."
                                    else -> "جهت دیدن مخاطبین واقعی، دکمه اعطای مجوز بالا را لمس کنید."
                                },
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = state.contacts,
                            key = { it.id }
                        ) { contact ->
                            SwipeToDeleteContactContainer(
                                contactId = contact.id,
                                onDelete = { deleteContactWithUndo(contact) },
                                modifier = Modifier.animateItem()
                            ) {
                                ContactItemCard(
                                    contact = contact,
                                    context = context,
                                    onClick = {
                                        if (onContactClick != null) {
                                            onContactClick(contact)
                                        } else {
                                            selectedContactIdForDetail = contact.id
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add New Contact ModalBottomSheet
    if (showAddDialog) {
        AddContactBottomSheet(
            onDismiss = { showAddDialog = false },
            onSaveContact = { name, phone, email, notes, photoUri ->
                if (contactViewModel != null) {
                    contactViewModel.insertContact(
                        name = name,
                        phone = phone,
                        email = email,
                        notes = notes,
                        photoUri = photoUri
                    )
                } else {
                    viewModel.addContact(
                        ContactDraft(
                            displayName = name,
                            primaryPhone = phone,
                            email = email,
                            notes = notes,
                            photoUri = photoUri
                        )
                    )
                }
                Toast.makeText(context, "مخاطب جدید با موفقیت ذخیره شد", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun ContactItemCard(
    contact: Contact,
    context: Context,
    onClick: () -> Unit = {}
) {
    val initial = contact.displayName.trim().take(1).uppercase()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ContactAvatar(
                name = contact.effectiveName,
                photoUri = contact.resolvedPhotoUri,
                size = 50.dp,
                fontSize = 18.sp
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = contact.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                val phone = contact.primaryPhone
                if (!phone.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Phone,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = phone,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Quick Copy Action
            val phoneToCopy = contact.primaryPhone
            if (!phoneToCopy.isNullOrBlank()) {
                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        val clip = android.content.ClipData.newPlainText("Phone Number", phoneToCopy)
                        clipboard.setPrimaryClip(clip)
                        Toast.makeText(context, "شماره تلفن کپی شد", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "کپی شماره",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
