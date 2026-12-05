package com.foodsocial.app.core.media

import android.content.ContentResolver
import android.content.Context
import java.io.File
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

private const val MaxPhotoBytes = 5 * 1024 * 1024
private val photoMimeTypes = setOf("image/jpeg", "image/png", "image/webp")

private suspend fun photoError(resolver: ContentResolver, uri: Uri, sizeError: String): String? =
    withContext(Dispatchers.IO) {
        val invalidImage = "Chỉ dùng ảnh JPG, PNG hoặc WebP hợp lệ."
        try {
            if (resolver.getType(uri) !in photoMimeTypes) return@withContext invalidImage
            val length = resolver.openInputStream(uri)?.use { stream ->
                val buffer = ByteArray(8192)
                var total = 0
                while (total <= MaxPhotoBytes) {
                    val count = stream.read(buffer)
                    if (count < 0) break
                    total += count
                }
                total
            } ?: return@withContext invalidImage
            when {
                length > MaxPhotoBytes -> sizeError
                decodePhoto(resolver, uri) == null -> invalidImage
                else -> null
            }
        } catch (_: IOException) {
            "Không đọc được ảnh đã chọn."
        } catch (_: SecurityException) {
            "Không đọc được ảnh đã chọn."
        }
    }

private fun decodePhoto(resolver: ContentResolver, uri: Uri): Bitmap? {
    return try {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        if (options.outMimeType !in photoMimeTypes) return null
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

internal enum class LocalPhotoType(val directory: String, val sizeError: String) {
    Review("review-photos", "Ảnh đánh giá tối đa 5 MB."),
    CookingPost("cooking-posts", "Ảnh thành quả tối đa 5 MB."),
    Avatar("avatars", "Ảnh đại diện tối đa 5 MB."),
    Recipe("recipe-photos", "Ảnh công thức tối đa 5 MB."),
    Assistant("ai-previews", "Ảnh xem trước tối đa 5 MB."),
}

/** Copies a validated selection into app-private storage before the picker grant expires. */
internal suspend fun storeLocalPhoto(context: Context, uri: Uri, type: LocalPhotoType): Pair<String?, String?> =
    withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val validationError = photoError(resolver, uri, type.sizeError)
        if (validationError != null) return@withContext null to validationError
        val appStorage = if (type == LocalPhotoType.Avatar || type == LocalPhotoType.CookingPost || type == LocalPhotoType.Review) context.filesDir else context.cacheDir
        val folder = File(appStorage, type.directory)
        var destination: File? = null
        var saved = false
        try {
            folder.mkdirs()
            val file = File.createTempFile("photo-", ".image", folder)
            destination = file
            val copied = resolver.openInputStream(uri)?.use { input ->
                file.outputStream().use { output ->
                    val buffer = ByteArray(8192)
                    var size = 0
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        size += count
                        if (size > MaxPhotoBytes) return@withContext null to type.sizeError
                        output.write(buffer, 0, count)
                    }
                    size > 0
                }
            } ?: false
            val localUri = Uri.fromFile(file)
            if (!copied || decodePhoto(resolver, localUri) == null) {
                return@withContext null to "Không đọc được ảnh đã chọn."
            }
            saved = true
            localUri.toString() to null
        } catch (_: IOException) {
            null to "Không lưu được ảnh đã chọn."
        } catch (_: SecurityException) {
            null to "Không đọc được ảnh đã chọn."
        } finally {
            if (!saved) destination?.delete()
        }
    }


@Composable
internal fun rememberLocalPhoto(uri: String?): State<ImageBitmap?> {
    val resolver = LocalContext.current.contentResolver
    return produceState<ImageBitmap?>(null, uri, resolver) {
        value = null
        if (uri != null) {
            val source = Uri.parse(uri)
            if (source.scheme == "file" || source.scheme == "content") {
                value = withContext(Dispatchers.IO) { decodePhoto(resolver, source)?.asImageBitmap() }
            }
        }
    }
}
