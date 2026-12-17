package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Creates a temporary FileProvider URI inside `cacheDir/camera_photos/` so
 * `ActivityResultContracts.TakePicture` works without needing CAMERA permission.
 */
fun createTempCameraImageUri(context: Context, prefix: String = "bryo_"): Uri? = runCatching {
    val dir = File(context.cacheDir, "camera_photos").apply { mkdirs() }
    val photoFile = File.createTempFile("${prefix}${System.currentTimeMillis()}_", ".jpg", dir)
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", photoFile)
}.getOrNull()

/**
 * Decodes a scaled bitmap (max edge 1024px) from a content URI and applies
 * EXIF orientation correction so phone camera photos always appear upright.
 */
suspend fun decodeOrientedMossBitmap(context: Context, uri: Uri): Bitmap? =
    withContext(Dispatchers.IO) {
        runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }

            val sampleSize = if (boundsOpts.outWidth > 0 && boundsOpts.outHeight > 0) {
                val maxEdge = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
                var factor = 1
                while (maxEdge / factor > 1024) {
                    factor *= 2
                }
                factor
            } else {
                1
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@runCatching null

            val orientation = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                context.contentResolver.openInputStream(uri)?.use { exifStream ->
                    ExifInterface(exifStream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL,
                    )
                } ?: ExifInterface.ORIENTATION_NORMAL
            } else {
                ExifInterface.ORIENTATION_NORMAL
            }

            val matrix = Matrix()
            when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
                ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
                ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
                else -> return@runCatching decoded
            }

            val rotated = Bitmap.createBitmap(
                decoded,
                0,
                0,
                decoded.width,
                decoded.height,
                matrix,
                true,
            )
            if (rotated != decoded) {
                decoded.recycle()
            }
            rotated
        }.getOrNull()
    }
