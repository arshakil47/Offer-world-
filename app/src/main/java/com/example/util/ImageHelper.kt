package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageHelper {
    private const val MAX_DIMENSION = 640
    private const val MAX_DATA_URI_LEN = 180_000
    const val DATA_URI_PREFIX = "data:image/jpeg;base64,"

    fun isSafeHttpsUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return false
        return try {
            val uri = Uri.parse(trimmed)
            uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank()
        } catch (_: Exception) {
            false
        }
    }

    suspend fun encodeBannerToDataUri(context: Context, uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: return@withContext Result.failure(IllegalStateException("Unable to read selected image"))
            val original = input.use { BitmapFactory.decodeStream(it) }
                ?: return@withContext Result.failure(IllegalStateException("Unsupported image format"))

            val maxSide = max(original.width, original.height).toFloat()
            val scale = if (maxSide > MAX_DIMENSION) MAX_DIMENSION / maxSide else 1f
            val targetW = (original.width * scale).toInt().coerceAtLeast(1)
            val targetH = (original.height * scale).toInt().coerceAtLeast(1)
            val resized = if (scale < 1f) {
                Bitmap.createScaledBitmap(original, targetW, targetH, true)
            } else {
                original
            }

            var quality = 78
            var encoded: String
            do {
                val out = ByteArrayOutputStream()
                resized.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val base64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                encoded = "$DATA_URI_PREFIX$base64"
                quality -= 12
            } while (encoded.length > MAX_DATA_URI_LEN && quality >= 28)

            if (resized !== original) resized.recycle()
            original.recycle()

            if (encoded.length > MAX_DATA_URI_LEN) {
                Result.failure(IllegalArgumentException("Image is too large even after compression. Please pick a simpler image."))
            } else {
                Result.success(encoded)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun decodeDataUri(dataUri: String): Bitmap? {
        if (!dataUri.startsWith(DATA_URI_PREFIX)) return null
        return try {
            val rawBase64 = dataUri.removePrefix(DATA_URI_PREFIX)
            val bytes = Base64.decode(rawBase64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }
}
