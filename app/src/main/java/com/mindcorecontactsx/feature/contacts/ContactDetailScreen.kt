package com.mindcorecontactsx.feature.contacts

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Notes
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mindcorecontactsx.core.common.ContactPhotoStorage
import com.mindcorecontactsx.core.designsystem.DarkPrimary
import com.mindcorecontactsx.core.designsystem.GlassBorderBrush
import com.mindcorecontactsx.core.messengers.MessengerHandoff
import com.mindcorecontactsx.core.messengers.MessengerType
import com.mindcorecontactsx.core.model.Contact
import com.mindcorecontactsx.core.model.ContactField
import com.mindcorecontactsx.core.model.ContactMimeTypes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full-screen Jetpack Compose detailed view opened when a contact is tapped in the LazyColumn.
 * Displays all contact fields — image, name, phone numbers, emails, notes, additional structured
 * fields (organization, address, website, events, custom), and metadata — in a clean layout.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactDetailScreen(
    contact: Contact?,
    isLocalRoomContact: Boolean,
    onNavigateBack: () -> Unit,
    onSendSmsClick: (Contact) -> Unit,
    onEditContact: ((name: String, phone: String, email: String, notes: String, photoUri: String?) -> Unit)? = null,
    onPhotoChanged: ((String?) -> Unit)? = null,
    onDeleteContact: ((Contact) -> Unit)? = null
) {
    val context = LocalContext.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showFullPhotoPreview by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "بازگشت به لیست مخاطبین",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                title = {
                    Text(
                        text = "جزئیات مخاطب",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    if (contact != null && onEditContact != null) {
                        IconButton(onClick = { showEditDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "ویرایش مخاطب",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    if (contact != null && onDeleteContact != null) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "حذف مخاطب",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        if (contact == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(56.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Text(
                        text = "مخاطب مورد نظر یافت نشد یا حذف شده است.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = onNavigateBack,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("بازگشت به لیست", fontWeight = FontWeight.Bold)
                    }
                }
            }
            return@Scaffold
        }

        val displayName = contact.effectiveName.ifBlank { "بدون نام" }
        val primaryPhone = contact.primaryPhone
        val primaryEmail = contact.primaryEmail
        val photoUri = contact.resolvedPhotoUri
        val phoneNumbers = contact.phoneNumbers
        val emailAddresses = contact.emailAddresses
        val notesEntries = remember(contact) {
            buildList {
                if (contact.notes.isNotBlank()) add(contact.notes.trim())
                contact.fields
                    .filter { it.mimeType == ContactMimeTypes.NOTE && it.rawValue.isNotBlank() }
                    .map { it.rawValue.trim() }
                    .filter { it !in this }
                    .forEach { add(it) }
            }
        }
        val extraFields = remember(contact.fields) {
            contact.fields.filter { field ->
                field.rawValue.isNotBlank() && field.mimeType !in setOf(
                    ContactMimeTypes.PHONE,
                    ContactMimeTypes.EMAIL,
                    ContactMimeTypes.NOTE,
                    ContactMimeTypes.PHOTO,
                    ContactMimeTypes.STRUCTURED_NAME
                )
            }
        }
        val formattedUpdatedAt = remember(contact.updatedAt) {
            runCatching {
                SimpleDateFormat("yyyy/MM/dd • HH:mm", Locale.getDefault()).format(Date(contact.updatedAt))
            }.getOrDefault("---")
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Hero Profile Header Card (Image, Name, Primary Info, Source Badge)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, GlassBorderBrush, RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (onPhotoChanged != null) {
                        ContactPhotoPickerSection(
                            name = displayName,
                            photoUri = photoUri,
                            onPhotoSelected = onPhotoChanged,
                            avatarSize = 104.dp
                        )
                    } else {
                        ContactAvatar(
                            name = displayName,
                            photoUri = photoUri,
                            size = 104.dp,
                            fontSize = 38.sp,
                            borderColor = MaterialTheme.colorScheme.primary,
                            borderWidth = 2.5.dp,
                            modifier = if (!photoUri.isNullOrBlank()) {
                                Modifier.clickable { showFullPhotoPreview = true }
                            } else {
                                Modifier
                            }
                        )
                    }

                    if (!photoUri.isNullOrBlank()) {
                        TextButton(
                            onClick = { showFullPhotoPreview = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "مشاهده بزرگ تصویر",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    if (!primaryPhone.isNullOrBlank()) {
                        Text(
                            text = primaryPhone,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (!primaryEmail.isNullOrBlank()) {
                        Text(
                            text = primaryEmail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storage,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (isLocalRoomContact) "ذخیره‌شده در پایگاه داده محلی" else "مخاطب دستگاه",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            // 2. Quick Communication Actions Bar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DetailQuickAction(
                        icon = Icons.Default.Call,
                        label = "تماس",
                        enabled = !primaryPhone.isNullOrBlank(),
                        onClick = {
                            if (!primaryPhone.isNullOrBlank()) {
                                MessengerHandoff.launchMessenger(context, MessengerType.CALL, primaryPhone)
                            }
                        }
                    )
                    DetailQuickAction(
                        icon = Icons.Default.Message,
                        label = "پیامک",
                        enabled = !primaryPhone.isNullOrBlank(),
                        onClick = { onSendSmsClick(contact) }
                    )
                    DetailQuickAction(
                        icon = Icons.Default.Email,
                        label = "ایمیل",
                        enabled = !primaryEmail.isNullOrBlank(),
                        onClick = {
                            if (!primaryEmail.isNullOrBlank()) {
                                launchEmailIntent(context, primaryEmail)
                            }
                        }
                    )
                    DetailQuickAction(
                        icon = Icons.Default.Send,
                        label = "واتساپ",
                        enabled = !primaryPhone.isNullOrBlank(),
                        onClick = {
                            if (!primaryPhone.isNullOrBlank()) {
                                MessengerHandoff.launchMessenger(context, MessengerType.WHATSAPP, primaryPhone)
                            }
                        }
                    )
                    DetailQuickAction(
                        icon = Icons.Default.Send,
                        label = "تلگرام",
                        enabled = !primaryPhone.isNullOrBlank(),
                        onClick = {
                            if (!primaryPhone.isNullOrBlank()) {
                                MessengerHandoff.launchMessenger(context, MessengerType.TELEGRAM, primaryPhone)
                            }
                        }
                    )
                }
            }

            // 3. Structured Identity & Phone Numbers Section
            DetailSectionCard(
                title = "شماره‌های تماس",
                icon = Icons.Default.Phone
            ) {
                if (phoneNumbers.isEmpty()) {
                    EmptyFieldPlaceholder("شماره تلفنی برای این مخاطب ثبت نشده است.")
                } else {
                    phoneNumbers.forEachIndexed { index, phoneField ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            )
                        }
                        val label = phoneField.label?.takeIf { it.isNotBlank() }
                            ?: if (phoneField.isPrimary || index == 0) "شماره اصلی" else "شماره تلفن"
                        val subtitle = phoneField.normalizedValue
                            .takeIf { it.isNotBlank() && it != phoneField.rawValue }
                        DetailFieldRow(
                            label = label,
                            value = phoneField.rawValue,
                            subtitle = subtitle,
                            onCopy = { copyTextToClipboard(context, "Phone", phoneField.rawValue, "شماره تلفن کپی شد") },
                            secondaryActionIcon = Icons.Default.Call,
                            secondaryActionDescription = "تماس با شماره",
                            onSecondaryAction = {
                                MessengerHandoff.launchMessenger(context, MessengerType.CALL, phoneField.rawValue)
                            }
                        )
                    }
                }
            }

            // 4. Email Addresses Section
            DetailSectionCard(
                title = "آدرس‌های ایمیل",
                icon = Icons.Default.Email
            ) {
                if (emailAddresses.isEmpty()) {
                    EmptyFieldPlaceholder("آدرس ایمیلی برای این مخاطب ثبت نشده است.")
                } else {
                    emailAddresses.forEachIndexed { index, emailField ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            )
                        }
                        val label = emailField.label?.takeIf { it.isNotBlank() }
                            ?: if (emailField.isPrimary || index == 0) "ایمیل اصلی" else "ایمیل"
                        DetailFieldRow(
                            label = label,
                            value = emailField.rawValue,
                            onCopy = { copyTextToClipboard(context, "Email", emailField.rawValue, "آدرس ایمیل کپی شد") },
                            secondaryActionIcon = Icons.Default.Email,
                            secondaryActionDescription = "ارسال ایمیل",
                            onSecondaryAction = { launchEmailIntent(context, emailField.rawValue) }
                        )
                    }
                }
            }

            // 5. Notes Section
            DetailSectionCard(
                title = "یادداشت‌ها",
                icon = Icons.Default.Notes
            ) {
                if (notesEntries.isEmpty()) {
                    EmptyFieldPlaceholder("یادداشتی برای این مخاطب ثبت نشده است.")
                } else {
                    notesEntries.forEachIndexed { index, noteText ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = noteText,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 22.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    copyTextToClipboard(context, "Notes", noteText, "یادداشت کپی شد")
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = "کپی یادداشت",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 6. Additional Structured Fields (Organization, Address, Website, Event, Custom)
            if (extraFields.isNotEmpty()) {
                DetailSectionCard(
                    title = "اطلاعات تکمیلی",
                    icon = Icons.Default.Info
                ) {
                    extraFields.forEachIndexed { index, field ->
                        if (index > 0) {
                            HorizontalDivider(
                                modifier = Modifier.padding(vertical = 8.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                            )
                        }
                        val (fieldIcon, defaultLabel) = extraFieldMeta(field)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = fieldIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            DetailFieldRow(
                                label = field.label?.takeIf { it.isNotBlank() } ?: defaultLabel,
                                value = field.rawValue,
                                modifier = Modifier.weight(1f),
                                onCopy = {
                                    copyTextToClipboard(context, defaultLabel, field.rawValue, "اطلاعات کپی شد")
                                }
                            )
                        }
                    }
                }
            }

            // 7. Record Metadata & Image Status Section
            DetailSectionCard(
                title = "اطلاعات سیستمی و تصویر",
                icon = Icons.Default.Schedule
            ) {
                MetadataInfoRow(
                    icon = Icons.Default.Person,
                    label = "نام نمایشی",
                    value = displayName
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                )
                MetadataInfoRow(
                    icon = Icons.Default.Photo,
                    label = "وضعیت تصویر پروفایل",
                    value = if (!photoUri.isNullOrBlank()) "تصویر اختصاصی ثبت شده" else "بدون تصویر (حرف اول نام)"
                )
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 8.dp),
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                )
                MetadataInfoRow(
                    icon = Icons.Default.Schedule,
                    label = "آخرین به‌روزرسانی",
                    value = formattedUpdatedAt
                )
                if (contact.sourceLinks.isNotEmpty()) {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                    )
                    MetadataInfoRow(
                        icon = Icons.Default.Storage,
                        label = "منابع همگام‌سازی‌شده",
                        value = "${contact.sourceLinks.size} منبع متصل"
                    )
                }
            }

            // 8. Bottom Action Buttons (Edit & Delete)
            if (onEditContact != null || onDeleteContact != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onEditContact != null) {
                        Button(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("ویرایش اطلاعات", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (onDeleteContact != null) {
                        OutlinedButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("حذف مخاطب", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (showEditDialog && onEditContact != null) {
            EditContactDialog(
                contact = contact,
                onDismiss = { showEditDialog = false },
                onSave = { name, phone, email, notes, updatedPhotoUri ->
                    onEditContact(name, phone, email, notes, updatedPhotoUri)
                    showEditDialog = false
                }
            )
        }

        if (showDeleteConfirm && onDeleteContact != null) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                shape = RoundedCornerShape(20.dp),
                title = { Text("حذف مخاطب", fontWeight = FontWeight.Bold) },
                text = {
                    Text("آیا از حذف «$displayName» اطمینان دارید؟")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteConfirm = false
                            onDeleteContact(contact)
                            onNavigateBack()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("حذف", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) {
                        Text("انصراف")
                    }
                }
            )
        }

        if (showFullPhotoPreview && !photoUri.isNullOrBlank()) {
            FullContactPhotoDialog(
                name = displayName,
                photoUri = photoUri,
                onDismiss = { showFullPhotoPreview = false }
            )
        }
    }
}

@Composable
private fun DetailSectionCard(
    title: String,
    icon: ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun DetailFieldRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onCopy: () -> Unit,
    secondaryActionIcon: ImageVector? = null,
    secondaryActionDescription: String? = null,
    onSecondaryAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (secondaryActionIcon != null && onSecondaryAction != null) {
                IconButton(onClick = onSecondaryAction) {
                    Icon(
                        imageVector = secondaryActionIcon,
                        contentDescription = secondaryActionDescription,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
            IconButton(onClick = onCopy) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = "کپی",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun MetadataInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyFieldPlaceholder(message: String) {
    Text(
        text = message,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
    )
}

@Composable
private fun DetailQuickAction(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val containerColor = if (enabled) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }
    val tintColor = if (enabled) {
        DarkPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .size(48.dp)
                .background(containerColor, CircleShape)
                .border(
                    width = 1.dp,
                    color = if (enabled) DarkPrimary.copy(alpha = 0.65f) else Color.Transparent,
                    shape = CircleShape
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tintColor,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}

@Composable
private fun FullContactPhotoDialog(
    name: String,
    photoUri: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = photoUri) {
        value = withContext(Dispatchers.IO) {
            ContactPhotoStorage.loadContactBitmap(context, photoUri, maxDimensionPx = 1024)?.asImageBitmap()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "بستن"
                        )
                    }
                }

                val loaded = bitmap
                if (loaded != null) {
                    Image(
                        bitmap = loaded,
                        contentDescription = "تصویر کامل $name",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "امکان بارگذاری تصویر وجود ندارد",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

private fun extraFieldMeta(field: ContactField): Pair<ImageVector, String> {
    return when (field.mimeType) {
        ContactMimeTypes.ORGANIZATION -> Icons.Default.Business to "سازمان / شغل"
        ContactMimeTypes.ADDRESS -> Icons.Default.LocationOn to "نشانی"
        ContactMimeTypes.WEBSITE -> Icons.Default.Language to "وب‌سایت"
        ContactMimeTypes.EVENT -> Icons.Default.Event to "رویداد / تاریخ"
        else -> Icons.Default.Info to "فیلد سفارشی"
    }
}

private fun copyTextToClipboard(
    context: Context,
    label: String,
    text: String,
    toastMessage: String
) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, toastMessage, Toast.LENGTH_SHORT).show()
}

private fun launchEmailIntent(context: Context, email: String) {
    try {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:${Uri.encode(email)}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Throwable) {
        Toast.makeText(context, "برنامه ایمیل روی دستگاه یافت نشد", Toast.LENGTH_SHORT).show()
    }
}
