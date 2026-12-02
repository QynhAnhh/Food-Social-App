package com.foodsocial.app.features.profile

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

private const val MaxAvatarBytes = 5 * 1024 * 1024
private val avatarMimeTypes = setOf("image/jpeg", "image/png", "image/webp")

internal suspend fun avatarPhotoError(resolver: ContentResolver, uri: Uri): String? =
    withContext(Dispatchers.IO) {
        val invalidImage = "Chỉ dùng ảnh JPG, PNG hoặc WebP hợp lệ."
        try {
            if (resolver.getType(uri) !in avatarMimeTypes) return@withContext invalidImage
            val length = resolver.openInputStream(uri)?.use { stream ->
                val buffer = ByteArray(8192)
                var total = 0
                while (total <= MaxAvatarBytes) {
                    val count = stream.read(buffer)
                    if (count < 0) break
                    total += count
                }
                total
            } ?: return@withContext invalidImage
            when {
                length > MaxAvatarBytes -> "Ảnh đại diện tối đa 5 MB."
                decodeAvatarPhoto(resolver, uri) == null -> invalidImage
                else -> null
            }
        } catch (_: IOException) {
            "Không đọc được ảnh đã chọn."
        } catch (_: SecurityException) {
            "Không đọc được ảnh đã chọn."
        }
    }

internal fun decodeAvatarPhoto(resolver: ContentResolver, uri: Uri): Bitmap? {
    return try {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        if (options.outMimeType !in avatarMimeTypes) return null
        var sample = 1
        while (maxOf(options.outWidth, options.outHeight) / sample > 512) sample *= 2
        options.inJustDecodeBounds = false
        options.inSampleSize = sample
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
    } catch (_: IOException) {
        null
    } catch (_: SecurityException) {
        null
    }
}
