package com.foodsocial.app.core.media

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import java.net.URI
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val maxPhotoBytes = 5 * 1024 * 1024
private val thumbnails = object : LruCache<String, Bitmap>(16 * 1024 * 1024) {
    override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
}

internal fun recipeThumbnailUri(value: String?): URI? = value?.let {
    runCatching { URI(it.trim()) }.getOrNull()?.takeIf { uri ->
        uri.scheme.equals("https", ignoreCase = true) && !uri.host.isNullOrBlank() &&
            uri.userInfo == null && (uri.port == -1 || uri.port == 443)
    }
}

@Composable
internal fun rememberRemoteRecipePhoto(url: String?) = produceState<ImageBitmap?>(null, url) {
    value = null
    val uri = recipeThumbnailUri(url) ?: return@produceState
    val key = uri.toASCIIString()
    value = withContext(Dispatchers.IO) {
        val bitmap = thumbnails.get(key) ?: runCatching { fetchThumbnail(uri) }.getOrNull()
            ?.also { thumbnails.put(key, it) }
        bitmap?.asImageBitmap()
    }
}

private fun fetchThumbnail(uri: URI): Bitmap? {
    val connection = uri.toURL().openConnection() as HttpsURLConnection
    try {
        connection.connectTimeout = 3500
        connection.readTimeout = 3500
        connection.instanceFollowRedirects = false
        if (connection.responseCode != 200 || connection.contentLength > maxPhotoBytes ||
            connection.contentType?.startsWith("image/") != true) return null
        val bytes = connection.inputStream.use { input ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8192)
            while (true) {
                val size = input.read(buffer)
                if (size < 0) break
                if (output.size() + size > maxPhotoBytes) return null
                output.write(buffer, 0, size)
            }
            output.toByteArray()
        }
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
        if (options.outWidth <= 0 || options.outHeight <= 0) return null
        while (maxOf(options.outWidth, options.outHeight) / options.inSampleSize.coerceAtLeast(1) > 1024) {
            options.inSampleSize = options.inSampleSize.coerceAtLeast(1) * 2
        }
        options.inJustDecodeBounds = false
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
    } finally {
        connection.disconnect()
    }
}
