package com.mindcorecontactsx.core.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

/**
 * Manages app-private persistent storage and safe downsampled decoding for contact photos
 * captured with the device camera or selected from the gallery.
 */
object ContactPhotoStorage {

    private const val PHOTOS_DIR_NAME = "contact_photos"
    private const val MAX_STORED_DIMENSION_PX = 512
    private const val JPEG_QUALITY = 85

    data class CameraPhotoTarget(
        val file: File,
        val contentUri: Uri,
        val persistedUriString: String
    )

    private fun getPhotosDirectory(context: Context): File {
        val dir = File(context.applicationContext.filesDir, PHOTOS_DIR_NAME)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    /**
     * Creates a dedicated app-private file and FileProvider URI for [ActivityResultContracts.TakePicture].
     */
    fun createCameraPhotoTarget(context: Context): CameraPhotoTarget {
        val appContext = context.applicationContext
        val dir = getPhotosDirectory(appContext)
        val photoFile = File(dir, "contact_cam_${UUID.randomUUID()}.jpg")
        val authority = "${appContext.packageName}.fileprovider"
        val contentUri = FileProvider.getUriForFile(appContext, authority, photoFile)
        return CameraPhotoTarget(
            file = photoFile,
            contentUri = contentUri,
            persistedUriString = Uri.fromFile(photoFile).toString()
        )
    }

    /**
     * Re-encodes a captured camera photo to a bounded resolution to save disk space and memory.
     * Deletes the file if capture failed or left an empty file.
     */
    fun finalizeCapturedPhoto(target: CameraPhotoTarget): String? {
        val file = target.file
        if (!file.exists() || file.length() <= 0L) {
            runCatching { file.delete() }
            return null
        }
        return try {
            val bitmap = decodeSampledFromFile(file, MAX_STORED_DIMENSION_PX)
            if (bitmap != null) {
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                }
                bitmap.recycle()
            }
            target.persistedUriString
        } catch (_: Throwable) {
            if (file.exists() && file.length() > 0L) target.persistedUriString else null
        }
    }

    /**
     * Copies a gallery image picked via SAF/Photo Picker into app-private storage so the stored
     * URI remains readable permanently across app restarts without expiring URI grants.
     */
    fun copyPickedPhotoToAppStorage(context: Context, sourceUri: Uri): String? {
        val appContext = context.applicationContext
        return try {
            val bitmap = decodeSampledFromUri(appContext, sourceUri, MAX_STORED_DIMENSION_PX)
                ?: return null
            val dir = getPhotosDirectory(appContext)
            val destFile = File(dir, "contact_pick_${UUID.randomUUID()}.jpg")
            FileOutputStream(destFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
            }
            bitmap.recycle()
            Uri.fromFile(destFile).toString()
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Safely decodes a persisted photo URI (`file://`, `content://`, or absolute path)
     * into a downsampled [Bitmap] suitable for Compose avatar display.
     */
    fun loadContactBitmap(
        context: Context,
        photoUri: String?,
        maxDimensionPx: Int = 256
    ): Bitmap? {
        val raw = photoUri?.trim().orEmpty()
        if (raw.isEmpty()) return null
        val appContext = context.applicationContext

        return try {
            when {
                raw.startsWith("file://") -> {
                    val path = Uri.parse(raw).path ?: return null
                    decodeSampledFromFile(File(path), maxDimensionPx)
                }
                raw.startsWith("content://") -> {
                    decodeSampledFromUri(appContext, Uri.parse(raw), maxDimensionPx)
                }
                raw.startsWith("/") -> {
                    decodeSampledFromFile(File(raw), maxDimensionPx)
                }
                else -> null
            }
        } catch (_: Throwable) {
            null
        }
    }

    private fun decodeSampledFromFile(file: File, maxDimensionPx: Int): Bitmap? {
        if (!file.exists() || !file.isFile || file.length() <= 0L) return null
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOptions)
        if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) return null

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(
                boundsOptions.outWidth,
                boundsOptions.outHeight,
                maxDimensionPx
            )
        }
        return BitmapFactory.decodeFile(file.absolutePath, decodeOptions)
    }

    private fun decodeSampledFromUri(context: Context, uri: Uri, maxDimensionPx: Int): Bitmap? {
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        } ?: return null

        if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) return null

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(
                boundsOptions.outWidth,
                boundsOptions.outHeight,
                maxDimensionPx
            )
        }
        return context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDimensionPx: Int): Int {
        var inSampleSize = 1
        var currentWidth = width
        var currentHeight = height
        while (currentWidth / 2 >= maxDimensionPx && currentHeight / 2 >= maxDimensionPx) {
            currentWidth /= 2
            currentHeight /= 2
            inSampleSize *= 2
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
