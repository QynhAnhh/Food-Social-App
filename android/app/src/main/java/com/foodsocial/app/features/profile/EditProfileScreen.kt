package com.foodsocial.app.features.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import com.foodsocial.app.core.media.LocalPhotoType
import com.foodsocial.app.core.media.storeLocalPhoto
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.ui.Alignment
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.CookMateButton
import com.foodsocial.app.core.designsystem.RecipeHeader
import kotlinx.coroutines.launch

@Composable
internal fun EditProfileScreen(
    initialName: String,
    initialAvatar: SampleAvatar,
    initialAvatarUri: String?,
    initialNickname: String?,
    initialBio: String?,
    guest: Boolean,
    onBack: () -> Unit,
    onSave: (ProfileEdits) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var avatar by rememberSaveable { mutableStateOf(initialAvatar) }
    var avatarUri by rememberSaveable { mutableStateOf(initialAvatarUri) }
    var avatarError by rememberSaveable { mutableStateOf<String?>(null) }
    var checkingPhoto by remember { mutableStateOf(false) }
    val photoFeedback = remember { BringIntoViewRequester() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                checkingPhoto = true
                try {
                    val (localUri, error) = storeLocalPhoto(context, uri, LocalPhotoType.Avatar)
                    avatarError = error
                    if (localUri != null) avatarUri = localUri
                    else photoFeedback.bringIntoView()
                } finally {
                    checkingPhoto = false
                }
            }
        }
    }
    var nickname by rememberSaveable { mutableStateOf(initialNickname.orEmpty()) }
    var bio by rememberSaveable { mutableStateOf(initialBio.orEmpty()) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val error = profileNameError(name)
    val nicknameError = when {
        guest || nickname == initialNickname -> null
        nicknameEditError(nickname) != null -> nicknameEditError(nickname)
        !sampleNicknameAvailable(nickname, initialNickname) -> "Nickname đã được sử dụng trong dữ liệu mẫu."
        else -> null
    }
    val bioError = profileBioError(bio)
    val save = {
        submitted = true
        if (!checkingPhoto && error == null && nicknameError == null && bioError == null) {
            onSave(ProfileEdits(name.trim(), nickname.takeUnless { guest }, bio.ifBlank { null }, avatar, avatarUri))
        }
    }

    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RecipeHeader("Chỉnh sửa hồ sơ", onBack)
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProfileAvatar(avatar, avatarUri)
            IconButton(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                enabled = !checkingPhoto,
            ) { Icon(Icons.Rounded.PhotoCamera, "Chọn ảnh đại diện từ thiết bị") }
        }
        Text(
            avatarError ?: if (checkingPhoto) "Đang kiểm tra ảnh…" else "JPG, PNG hoặc WebP · tối đa 5 MB.",
            modifier = Modifier.bringIntoViewRequester(photoFeedback)
                .semantics { liveRegion = LiveRegionMode.Polite },
            color = if (avatarError == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
        ProfileNameField(name, { name = it }, error.takeIf { submitted }, onDone = save)
        if (!guest) {
            NicknameField(nickname, { nickname = it }, nicknameError.takeIf { submitted }, "3–20 ký tự khi thay đổi nickname.")
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Tiểu sử") },
                supportingText = { Text(bioError ?: "${bio.length}/300") },
                isError = bioError != null,
                minLines = 2,
                shape = MaterialTheme.shapes.small,
            )
        }
        Text("Ảnh đại diện mẫu", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SampleAvatar.entries.forEach { item ->
                FilterChip(
                    selected = item == avatar && avatarUri == null,
                    enabled = !checkingPhoto,
                    onClick = {
                        avatar = item
                        avatarUri = null
                        avatarError = null
                    },
                    label = { Text("${item.symbol} ${item.label}") },
                )
            }
        }
        CookMateButton("Lưu hồ sơ", save, Modifier.fillMaxWidth(), enabled = !checkingPhoto)
    }
}
