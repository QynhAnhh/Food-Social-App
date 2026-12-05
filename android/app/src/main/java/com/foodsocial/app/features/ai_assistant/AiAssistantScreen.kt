package com.foodsocial.app.features.ai_assistant

import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.foodsocial.app.BuildConfig
import com.foodsocial.app.core.media.LocalPhotoType
import com.foodsocial.app.core.media.rememberLocalPhoto
import com.foodsocial.app.core.media.storeLocalPhoto
import com.foodsocial.app.ui.theme.cookMateAiBackground
import kotlinx.coroutines.launch

@Composable
internal fun AiAssistantScreen(model: AiAssistantViewModel, onBack: () -> Unit, onHistory: () -> Unit) {
    val state = model.state
    val messages = state.active?.messages.orEmpty()
    val status = state.status
    val listState = rememberLazyListState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val localNetworkPermission = "android.permission.ACCESS_LOCAL_NETWORK"
    val needsLocalNetworkPermission = BuildConfig.DEBUG && Build.VERSION.SDK_INT >= 37 &&
        BuildConfig.AI_BASE_URL.startsWith("http://10.0.2.2:")
    var localNetworkGranted by rememberSaveable { mutableStateOf<Boolean?>(null) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        localNetworkGranted = granted
    }
    fun withAiNetwork(action: () -> Unit) {
        if (needsLocalNetworkPermission &&
            context.checkSelfPermission(localNetworkPermission) != PackageManager.PERMISSION_GRANTED
        ) {
            localNetworkGranted = null
            permissionLauncher.launch(localNetworkPermission)
        } else {
            localNetworkGranted = true
            action()
        }
    }
    var photoUri by rememberSaveable(state.activeId) { mutableStateOf<String?>(null) }
    var photoError by rememberSaveable(state.activeId) { mutableStateOf<String?>(null) }
    var picking by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            picking = true
            scope.launch {
                try {
                    val (stored, error) = storeLocalPhoto(context, uri, LocalPhotoType.Assistant)
                    photoError = error
                    if (stored != null) photoUri = stored
                } finally {
                    picking = false
                }
            }
        }
    }
    val photo by rememberLocalPhoto(photoUri)
    val itemCount = messages.size + (if (status == null) 0 else 1)
    LaunchedEffect(state.activeId, itemCount, messages.size) {
        if (itemCount > 0) listState.scrollToItem(itemCount - 1)
    }

    Column(Modifier.fillMaxSize().background(cookMateAiBackground()).imePadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.Close, "Đóng CookMate AI") }
            Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                Text("CookMate AI", Modifier.weight(1f, fill = false),
                    style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.width(6.dp))
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
                    Text("Beta", Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
            IconButton(onClick = onHistory) { Icon(Icons.Rounded.History, "Lịch sử trò chuyện") }
            IconButton(onClick = {
                photoUri = null
                photoError = null
                model.newChat()
            }) { Icon(Icons.Rounded.Edit, "Cuộc trò chuyện mới") }
        }
        Text("Lịch sử trên thiết bị", Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(), state = listState,
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (messages.isEmpty()) item("welcome") {
                AiWelcome { prompt -> if (!picking) withAiNetwork { model.send(prompt) } }
            }
            items(messages) { AiMessageBubble(it) }
            if (status != null) item("status") {
                val error = if (state.canRetry) state.error else "Câu hỏi trước vượt giới hạn 700 ký tự."
                AiProcessing(status, error, state.canRetry) { withAiNetwork(model::retry) }
            }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)) {
            photo?.let {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Image(it, "Xem trước ảnh đã chọn", Modifier.size(52.dp).clip(MaterialTheme.shapes.small),
                        contentScale = ContentScale.Crop)
                    Text("Ảnh chỉ để xem trước trên thiết bị.", Modifier.weight(1f),
                        style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = { photoUri = null; photoError = null }, enabled = !picking) {
                        Icon(Icons.Rounded.Close, "Bỏ ảnh đã chọn")
                    }
                }
            }
            photoError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            if (needsLocalNetworkPermission && localNetworkGranted != true &&
                context.checkSelfPermission(localNetworkPermission) != PackageManager.PERMISSION_GRANTED
            ) {
                Text(
                    if (localNetworkGranted == false) "Hãy cho phép Thiết bị ở gần trong Cài đặt để kết nối CookMate AI."
                    else "Cho phép truy cập mạng cục bộ, rồi bấm gửi lại để kết nối CookMate AI.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            val trimmedDraft = state.draft.trim()
            val overLimit = trimmedDraft.codePointCount(0, trimmedDraft.length) > AiMessageLimit
            if (overLimit) {
                Text("Câu hỏi dài tối đa 700 ký tự.", color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall)
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                OutlinedTextField(
                    state.draft, model::type, Modifier.weight(1f),
                    placeholder = { Text("Hỏi CookMate AI...") },
                    maxLines = 4,
                    isError = overLimit,
                    shape = MaterialTheme.shapes.small,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    ),
                    trailingIcon = {
                        IconButton(enabled = !picking, onClick = {
                            picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }) { Icon(Icons.Rounded.AddPhotoAlternate, "Chọn ảnh từ thiết bị") }
                    },
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(
                    onClick = {
                        withAiNetwork {
                            model.send()
                            photoUri = null
                            photoError = null
                        }
                    },
                    enabled = state.canSend && !picking,
                    modifier = Modifier.size(48.dp),
                    shape = CircleShape,
                ) { Icon(Icons.AutoMirrored.Rounded.Send, "Gửi tin nhắn") }
            }
            Text("AI có thể mắc sai lầm. Hãy kiểm tra thông tin trước khi áp dụng.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
