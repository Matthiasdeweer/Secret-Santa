package com.secretsanta.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import kotlin.math.max

object ImageUtils {
    /**
     * Scales down and compresses a picked image URI to ~100-200 KB JPEG bytes
     * so Supabase free-tier storage stays tiny.
     */
    fun compressImageUri(context: Context, uri: Uri, maxDim: Int = 512, quality: Int = 80): ByteArray? {
        return try {
            val input = context.contentResolver.openInputStream(uri) ?: return null
            val original = BitmapFactory.decodeStream(input)
            input.close()
            if (original == null) return null

            val ratio = max(original.width, original.height).toFloat() / maxDim.toFloat()
            val scaled = if (ratio > 1f) {
                Bitmap.createScaledBitmap(
                    original,
                    (original.width / ratio).toInt().coerceAtLeast(1),
                    (original.height / ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                original
            }

            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            if (scaled != original) scaled.recycle()
            original.recycle()
            out.toByteArray()
        } catch (_: Exception) {
            null
        }
    }
}
