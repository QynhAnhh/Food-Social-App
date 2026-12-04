package com.foodsocial.app.features.profile

import androidx.activity.compose.BackHandler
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
    initialAvatarUri: String?,
    initialNickname: String?,
    initialBio: String?,
    guest: Boolean,
    onBack: () -> Unit,
    onSave: (ProfileEdits) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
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
    var confirmDiscard by rememberSaveable { mutableStateOf(false) }
    val nicknameError = when {
        guest || nickname == initialNickname -> null
        nicknameEditError(nickname) != null -> nicknameEditError(nickname)
        !sampleNicknameAvailable(nickname, initialNickname) -> "Nickname đã được sử dụng trong dữ liệu mẫu."
        else -> null
    }
    val bioError = profileBioError(bio)
    val leave: () -> Unit = {
        if (name != initialName || nickname != initialNickname.orEmpty() ||
            bio != initialBio.orEmpty() || avatarUri != initialAvatarUri) confirmDiscard = true else onBack()
    }
    BackHandler(onBack = leave)
    val save = {
        submitted = true
        if (!checkingPhoto && error == null && nicknameError == null && bioError == null) {
            onSave(ProfileEdits(name.trim(), nickname.takeUnless { guest }, bio.ifBlank { null }, SampleAvatar.Chef, avatarUri))
        }
    }

    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RecipeHeader("Chỉnh sửa hồ sơ", leave)
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProfileAvatar(SampleAvatar.Chef, avatarUri, neutral = true)
            Spacer(Modifier.width(12.dp))
            OutlinedButton(
                shape = MaterialTheme.shapes.small,
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                enabled = !checkingPhoto,
            ) { Text("Thay đổi ảnh đại diện") }
        }
        Text(
            avatarError ?: if (checkingPhoto) "Đang kiểm tra ảnh…" else "JPG, PNG hoặc WebP · tối đa 5 MB.",
            modifier = Modifier.bringIntoViewRequester(photoFeedback)
                .semantics { liveRegion = LiveRegionMode.Polite },
            color = if (avatarError == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
        )
        ProfileNameField(name, { name = it }, error.takeIf { submitted }, onDone = save, label = "Họ và tên")
        if (!guest) {
            NicknameField(nickname, { nickname = it }, nicknameError.takeIf { submitted }, "3–30 ký tự gồm chữ thường, số, dấu chấm hoặc gạch dưới. Kiểm tra khả dụng chỉ dùng dữ liệu mẫu.")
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
        CookMateButton("Lưu hồ sơ", save, Modifier.fillMaxWidth(), enabled = !checkingPhoto)
    }
    if (confirmDiscard) {
        AlertDialog(
            onDismissRequest = { confirmDiscard = false },
            shape = MaterialTheme.shapes.medium,
            title = { Text("Bỏ thay đổi hồ sơ?") },
            text = { Text("Các thay đổi chưa lưu sẽ mất.") },
            confirmButton = { TextButton(onClick = onBack) { Text("Bỏ thay đổi") } },
            dismissButton = { TextButton(onClick = { confirmDiscard = false }) { Text("Tiếp tục sửa") } },
        )
    }
}
