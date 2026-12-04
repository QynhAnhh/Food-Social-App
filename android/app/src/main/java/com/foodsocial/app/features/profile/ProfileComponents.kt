package com.foodsocial.app.features.profile

import androidx.compose.foundation.Image
import com.foodsocial.app.core.media.rememberLocalPhoto
import com.foodsocial.app.core.media.rememberRemoteRecipePhoto
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp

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
internal fun ProfileNameField(name: String, onChange: (String) -> Unit, error: String?, label: String = "Họ tên", onDone: () -> Unit) {
    OutlinedTextField(
        value = name,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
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
internal fun ProfileAvatar(avatar: SampleAvatar, avatarUri: String? = null, size: androidx.compose.ui.unit.Dp = 72.dp, neutral: Boolean = false) {
    val localPhoto by rememberLocalPhoto(avatarUri.takeUnless { it?.startsWith("http") == true })
    val remotePhoto by rememberRemoteRecipePhoto(avatarUri.takeIf { it?.startsWith("http") == true })
    val photo = localPhoto ?: remotePhoto
    Surface(
        modifier = Modifier.size(size).semantics {
            contentDescription = when {
                photo != null -> "Ảnh đại diện đã chọn"
                neutral -> "Ảnh đại diện mặc định"
                else -> "Ảnh đại diện: ${avatar.label}"
            }
        },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
    ) {
        val image = photo
        if (image != null) {
            Image(image, null, contentScale = ContentScale.Crop)
        } else {
            Box(contentAlignment = Alignment.Center) {
                if (neutral) Icon(Icons.Rounded.Person, null, Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                else Text(avatar.symbol, style = MaterialTheme.typography.headlineMedium)
            }
        }
    }
}
