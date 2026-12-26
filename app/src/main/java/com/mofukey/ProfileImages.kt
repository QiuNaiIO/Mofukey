package com.mofukey

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.exifinterface.media.ExifInterface
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.roundToInt

const val AvatarFileName = "avatar.jpg"
const val CoverFileName = "cover.jpg"
const val AvatarMaxDimension = 640
const val CoverMaxDimension = 1600

fun profileImageFile(context: Context, name: String): File =
    File(context.filesDir, "profile/$name").also { it.parentFile?.mkdirs() }

suspend fun importProfileImage(
    context: Context,
    uri: Uri,
    destination: File,
    maxDimension: Int,
): Boolean = withContext(Dispatchers.IO) {
    runCatching {
        val bitmap = decodeScaledBitmap(context, uri, maxDimension) ?: return@runCatching false
        try {
            writeJpeg(bitmap, destination)
        } finally {
            bitmap.recycle()
        }
    }.getOrDefault(false)
}

@Composable
fun rememberProfileImage(path: String?): ImageBitmap? {
    val image by produceState<ImageBitmap?>(initialValue = null, path) {
        value = withContext(Dispatchers.IO) {
            path?.let { file -> runCatching { BitmapFactory.decodeFile(file)?.asImageBitmap() }.getOrNull() }
        }
    }
    return image
}

private fun decodeScaledBitmap(context: Context, uri: Uri, maxDimension: Int): Bitmap? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        decodeModern(context, uri, maxDimension)
    } else {
        decodeLegacy(context, uri, maxDimension)
    }

private fun decodeModern(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
    val source = ImageDecoder.createSource(context.contentResolver, uri)
    return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        val width = info.size.width.coerceAtLeast(1)
        val height = info.size.height.coerceAtLeast(1)
        val longest = max(width, height)
        if (longest > maxDimension) {
            val scale = maxDimension.toFloat() / longest
            decoder.setTargetSize(
                (width * scale).roundToInt().coerceAtLeast(1),
                (height * scale).roundToInt().coerceAtLeast(1),
            )
        }
    }
}

private fun decodeLegacy(context: Context, uri: Uri, maxDimension: Int): Bitmap? {
    val resolver = context.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    val options = BitmapFactory.Options().apply {
        inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, maxDimension)
    }
    var bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) } ?: return null
    val orientation = runCatching {
        resolver.openInputStream(uri)?.use { stream ->
            ExifInterface(stream).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )
        } ?: ExifInterface.ORIENTATION_NORMAL
    }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)
    bitmap = applyOrientation(bitmap, orientation)

    val longest = max(bitmap.width, bitmap.height)
    if (longest > maxDimension) {
        val scale = maxDimension.toFloat() / longest
        val scaled = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).roundToInt().coerceAtLeast(1),
            (bitmap.height * scale).roundToInt().coerceAtLeast(1),
            true,
        )
        if (scaled !== bitmap) bitmap.recycle()
        bitmap = scaled
    }
    return bitmap
}

private fun sampleSize(width: Int, height: Int, maxDimension: Int): Int {
    var sample = 1
    var longest = max(width, height)
    while (longest / 2 >= maxDimension) {
        longest /= 2
        sample *= 2
    }
    return sample
}

private fun applyOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.setRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.setRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.setRotate(-90f)
        else -> return bitmap
    }
    val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    if (rotated !== bitmap) bitmap.recycle()
    return rotated
}

private fun writeJpeg(bitmap: Bitmap, destination: File): Boolean {
    val parent = destination.parentFile ?: return false
    if (!parent.exists() && !parent.mkdirs()) return false
    val temp = File(parent, "${destination.name}.tmp")
    val written = temp.outputStream().use { output ->
        bitmap.compress(Bitmap.CompressFormat.JPEG, 92, output)
    }
    if (!written) {
        temp.delete()
        return false
    }
    if (destination.exists()) destination.delete()
    if (!temp.renameTo(destination)) {
        temp.copyTo(destination, overwrite = true)
        temp.delete()
    }
    return true
}
