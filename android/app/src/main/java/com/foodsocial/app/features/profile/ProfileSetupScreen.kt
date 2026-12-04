package com.foodsocial.app.features.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.CookMateButton
import com.foodsocial.app.core.designsystem.RecipeHeader
import com.foodsocial.app.core.designsystem.CookMateLogo
import kotlinx.coroutines.delay

@Composable
internal fun ProfileSetupScreen(onComplete: (String, String) -> Unit, onBack: () -> Unit) {
    var name by rememberSaveable { mutableStateOf("") }
    var nickname by rememberSaveable { mutableStateOf("") }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var availability by remember(nickname) { mutableStateOf(NicknameAvailability.Idle) }
    val nicknameError = nicknameSetupError(nickname)
    val nameError = profileNameError(name)
    LaunchedEffect(nickname) {
        if (nicknameError == null && nickname.length <= 20) {
            availability = NicknameAvailability.Checking
            delay(300)
            availability = if (sampleNicknameAvailable(nickname)) NicknameAvailability.Available else NicknameAvailability.Taken
        }
    }

    fun submit() {
        submitted = true
        if (nameError == null && nicknameError == null && availability != NicknameAvailability.Checking &&
            sampleNicknameAvailable(nickname)
        ) {
            onComplete(name.trim(), nickname)
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RecipeHeader("Thiết lập hồ sơ", onBack)
            CookMateLogo(Modifier.size(64.dp).align(androidx.compose.ui.Alignment.CenterHorizontally), badge = true)
            Text("Thiết lập tài khoản mẫu. Nickname dùng để nhận diện hồ sơ.", style = MaterialTheme.typography.bodyMedium)
            NicknameField(
                value = nickname,
                onChange = { nickname = it },
                error = nicknameError.takeIf { submitted } ?: "Nickname đã được sử dụng trong dữ liệu mẫu."
                    .takeIf { availability == NicknameAvailability.Taken },
                hint = when (availability) {
                    NicknameAvailability.Checking -> "Đang kiểm tra dữ liệu mẫu…"
                    NicknameAvailability.Available -> "Có thể sử dụng trong phiên mẫu."
                    else -> if (nicknameError == null && nickname.length > 20) {
                        "Nickname 21–30 ký tự được kiểm tra khi lưu."
                    } else "3–30 ký tự, chỉ dùng chữ thường, số, dấu chấm hoặc gạch dưới."
                },
            )
            ProfileNameField(name, { name = it }, nameError.takeIf { submitted }, onDone = ::submit)
            CookMateButton(
                "Vào CookMate",
                ::submit,
                Modifier.fillMaxWidth(),
                enabled = availability != NicknameAvailability.Checking,
            )
        }
    }
}
