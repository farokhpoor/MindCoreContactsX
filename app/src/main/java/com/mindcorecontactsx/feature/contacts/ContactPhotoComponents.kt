package com.mindcorecontactsx.feature.contacts

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.mindcorecontactsx.core.common.ContactPhotoStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Circular contact avatar that decodes a persisted [photoUri] asynchronously off the main thread
 * and falls back cleanly to the contact's initial letter when no photo is available.
 */
@Composable
fun ContactAvatar(
    name: String,
    photoUri: String?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    fontSize: TextUnit = 18.sp,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    containerBrush: Brush? = null,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    borderColor: Color? = null,
    borderWidth: Dp = 1.5.dp
) {
    val context = LocalContext.current
    val initial = name.trim().take(1).uppercase().ifBlank { "?" }

    val imageBitmap by produceState(
        initialValue = null as androidx.compose.ui.graphics.ImageBitmap?,
        key1 = photoUri
    ) {
        value = if (photoUri.isNullOrBlank()) {
            null
        } else {
            withContext(Dispatchers.IO) {
                ContactPhotoStorage.loadContactBitmap(context, photoUri)?.asImageBitmap()
            }
        }
    }

    val baseModifier = modifier
        .size(size)
        .clip(CircleShape)
        .let { m ->
            if (containerBrush != null) m.background(containerBrush) else m.background(containerColor)
        }
        .let { m ->
            if (borderColor != null) m.border(borderWidth, borderColor, CircleShape) else m
        }

    Box(
        modifier = baseModifier,
        contentAlignment = Alignment.Center
    ) {
        val loaded = imageBitmap
        if (loaded != null) {
            Image(
                bitmap = loaded,
                contentDescription = "تصویر مخاطب $name",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = initial,
                color = contentColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSize
            )
        }
    }
}

/**
 * Interactive photo selector allowing the user to take a photo with the device camera
 * (via FileProvider + TakePicture) or pick an image from the device gallery, persisting
 * the result in app-private storage and emitting the saved URI string.
 */
@Composable
fun ContactPhotoPickerSection(
    name: String,
    photoUri: String?,
    onPhotoSelected: (String?) -> Unit,
    modifier: Modifier = Modifier,
    avatarSize: Dp = 80.dp
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var pendingCameraTarget by remember { mutableStateOf<ContactPhotoStorage.CameraPhotoTarget?>(null) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val target = pendingCameraTarget
        pendingCameraTarget = null
        if (success && target != null) {
            coroutineScope.launch {
                val persisted = withContext(Dispatchers.IO) {
                    ContactPhotoStorage.finalizeCapturedPhoto(target)
                }
                if (persisted != null) {
                    onPhotoSelected(persisted)
                } else {
                    Toast.makeText(context, "خطا در ذخیره عکس دوربین", Toast.LENGTH_SHORT).show()
                }
            }
        } else if (target != null) {
            runCatching { target.file.delete() }
        }
    }

    fun launchCameraCapture() {
        try {
            val target = ContactPhotoStorage.createCameraPhotoTarget(context)
            pendingCameraTarget = target
            takePictureLauncher.launch(target.contentUri)
        } catch (_: Throwable) {
            pendingCameraTarget = null
            Toast.makeText(context, "دوربین در دسترس نیست", Toast.LENGTH_SHORT).show()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            launchCameraCapture()
        } else {
            Toast.makeText(context, "برای گرفتن عکس، مجوز دسترسی به دوربین لازم است", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { pickedUri ->
        if (pickedUri != null) {
            coroutineScope.launch {
                val persisted = withContext(Dispatchers.IO) {
                    ContactPhotoStorage.copyPickedPhotoToAppStorage(context, pickedUri)
                }
                if (persisted != null) {
                    onPhotoSelected(persisted)
                } else {
                    Toast.makeText(context, "امکان بارگذاری تصویر انتخاب‌شده وجود ندارد", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            ContactAvatar(
                name = name,
                photoUri = photoUri,
                size = avatarSize,
                fontSize = 28.sp,
                borderColor = MaterialTheme.colorScheme.primary,
                borderWidth = 2.dp
            )
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    val hasCameraPermission = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasCameraPermission) {
                        launchCameraCapture()
                    } else {
                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("دوربین", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = {
                    try {
                        galleryPickerLauncher.launch("image/*")
                    } catch (_: Throwable) {
                        Toast.makeText(context, "امکان باز کردن گالری وجود ندارد", Toast.LENGTH_SHORT).show()
                    }
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("گالری", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (!photoUri.isNullOrBlank()) {
            TextButton(
                onClick = { onPhotoSelected(null) },
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "حذف تصویر",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
