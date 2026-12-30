package com.example.nutri.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max

/**
 * Downscales and compresses meal photos off the main thread before sending them
 * to Gemini or a backend vision endpoint.
 *
 * Sweet spot for vision LLMs: max 1024px longest side, JPEG quality ~80%.
 * Keeps plate rims, katori edges, and oil sheen sharp while cutting upload size ~5x.
 */
class ImageCompressor(private val context: Context) {

    suspend fun compressUri(
        uri: Uri,
        maxDimensionPx: Int = 1024,
        quality: Int = 80
    ): ByteArray = withContext(Dispatchers.IO) {
        val original = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream)
        } ?: error("Unable to open selected image.")

        compressBitmap(original, maxDimensionPx = maxDimensionPx, quality = quality)
    }

    suspend fun compressBitmap(
        bitmap: Bitmap,
        maxDimensionPx: Int = 1024,
        quality: Int = 80
    ): ByteArray = withContext(Dispatchers.IO) {
        val width = bitmap.width
        val height = bitmap.height
        val longestSide = max(width, height)

        val scaled = if (longestSide > maxDimensionPx && longestSide > 0) {
            val scale = maxDimensionPx.toFloat() / longestSide
            Bitmap.createScaledBitmap(
                bitmap,
                (width * scale).toInt().coerceAtLeast(1),
                (height * scale).toInt().coerceAtLeast(1),
                true
            )
        } else {
            bitmap
        }

        ByteArrayOutputStream().use { out ->
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            if (scaled !== bitmap) scaled.recycle()
            out.toByteArray()
        }
    }
}
