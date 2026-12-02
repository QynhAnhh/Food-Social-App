package com.foodsocial.app.features.profile

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

internal enum class SampleAvatar(val symbol: String, val label: String) {
    Chef("🍳", "Chảo trứng"),
    Sprout("🌱", "Mầm xanh"),
    Soup("🍲", "Nồi canh"),
    Tomato("🍅", "Cà chua"),
}

internal fun profileNameError(name: String): String? = when {
    name.isBlank() -> "Vui lòng nhập tên hiển thị."
    name.trim().length > 80 -> "Họ tên tối đa 80 ký tự."
    else -> null
}

@Composable
internal fun ProfileNameField(name: String, onChange: (String) -> Unit, error: String?, onDone: () -> Unit) {
    OutlinedTextField(
        value = name,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Họ tên") },
        singleLine = true,
        shape = MaterialTheme.shapes.small,
        isError = error != null,
        supportingText = { error?.let { Text(it) } },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
    )
}

@Composable
internal fun NicknameField(value: String, onChange: (String) -> Unit, error: String?, hint: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text("Nickname") },
        supportingText = { Text(error ?: hint) },
        singleLine = true,
        isError = error != null,
        shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(autoCorrectEnabled = false, imeAction = ImeAction.Next),
    )
}

@Composable
internal fun ProfileAvatar(avatar: SampleAvatar, avatarUri: String? = null) {
    val resolver = LocalContext.current.contentResolver
    val photo by produceState<ImageBitmap?>(null, avatarUri, resolver) {
        value = avatarUri?.let {
            withContext(Dispatchers.IO) { decodeAvatarPhoto(resolver, Uri.parse(it))?.asImageBitmap() }
        }
    }
    Surface(
        modifier = Modifier.size(72.dp).semantics {
            contentDescription = if (photo == null) "Ảnh đại diện: ${avatar.label}" else "Ảnh đại diện đã chọn"
        },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
    ) {
        val image = photo
        if (image != null) {
            Image(image, null, contentScale = ContentScale.Crop)
        } else {
            Box(contentAlignment = Alignment.Center) {
                Text(avatar.symbol, style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}
