package com.example.gametrackerproject.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Reusable component that safely loads a locally saved CameraX photo from internal storage
 * without blocking the main UI thread.
 */
@Composable
fun GamePhotoCard(
    photoPath: String?,
    modifier: Modifier = Modifier
) {
    if (photoPath.isNullOrBlank()) return

    val imageBitmap by produceState<ImageBitmap?>(initialValue = null, key1 = photoPath) {
        value = withContext(Dispatchers.IO) {
            loadRotatedBitmap(photoPath)?.asImageBitmap()
        }
    }

    imageBitmap?.let { bitmap ->
        Card(
            shape = RoundedCornerShape(12.dp),
            modifier = modifier.fillMaxWidth()
        ) {
            Image(
                bitmap = bitmap,
                contentDescription = "Captured game photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            )
        }
    }
}

/**
 * Decodes a downsampled bitmap from disk and corrects its orientation using EXIF metadata.
 */
private fun loadRotatedBitmap(path: String): Bitmap? {
    val file = File(path)
    if (!file.exists()) return null

    val options = BitmapFactory.Options().apply {
        inSampleSize = 2 // Downsample to keep memory usage low
    }
    val rawBitmap = BitmapFactory.decodeFile(file.absolutePath, options) ?: return null

    val exif = runCatching { ExifInterface(file.absolutePath) }.getOrNull()
    val orientation = exif?.getAttributeInt(
        ExifInterface.TAG_ORIENTATION,
        ExifInterface.ORIENTATION_NORMAL
    ) ?: ExifInterface.ORIENTATION_NORMAL

    val rotationDegrees = when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }

    if (rotationDegrees == 0f) return rawBitmap

    val matrix = Matrix().apply { postRotate(rotationDegrees) }
    return Bitmap.createBitmap(
        rawBitmap,
        0,
        0,
        rawBitmap.width,
        rawBitmap.height,
        matrix,
        true
    )
}