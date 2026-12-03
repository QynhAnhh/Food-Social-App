package com.foodsocial.app.features.ai_assistant

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.foodsocial.app.core.designsystem.RecipeHeader

@Composable
internal fun AiChatHistoryScreen(model: AiAssistantViewModel, onBack: () -> Unit) {
    var renameId by rememberSaveable { mutableStateOf<String?>(null) }
    var deleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var title by rememberSaveable { mutableStateOf("") }
    val chats = model.state.conversations
    LazyColumn(
        Modifier.fillMaxSize().imePadding(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            RecipeHeader("Lịch sử trò chuyện", onBack)
            Text("Lưu trên thiết bị", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = { model.newChat(); onBack() }) {
                Icon(Icons.Rounded.Add, null)
                Text("Cuộc trò chuyện mới")
            }
        }
        if (chats.isEmpty()) item { Text("Chưa có cuộc trò chuyện.") }
        items(chats, key = { it.id }) { chat ->
            Card(onClick = { model.open(chat.id); onBack() }, shape = MaterialTheme.shapes.medium) {
                Row(Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(chat.title, style = MaterialTheme.typography.titleMedium,
                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text("${chat.messages.size} tin nhắn", style = MaterialTheme.typography.bodySmall)
                    }
                    IconButton(onClick = { title = chat.title; renameId = chat.id }) {
                        Icon(Icons.Rounded.Edit, "Đổi tên cuộc trò chuyện")
                    }
                    IconButton(onClick = { deleteId = chat.id }) {
                        Icon(Icons.Rounded.Delete, "Xóa cuộc trò chuyện")
                    }
                }
            }
        }
    }
    renameId?.let { id ->
        AlertDialog(
            onDismissRequest = { renameId = null },
            shape = MaterialTheme.shapes.medium,
            title = { Text("Đổi tên cuộc trò chuyện") },
            text = {
                OutlinedTextField(title, { title = it.take(AiTitleLimit) },
                    label = { Text("Tên cuộc trò chuyện") }, singleLine = true,
                    shape = MaterialTheme.shapes.small)
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank(), onClick = { model.rename(id, title); renameId = null }) {
                    Text("Lưu")
                }
            },
            dismissButton = { TextButton(onClick = { renameId = null }) { Text("Hủy") } },
        )
    }
    deleteId?.let { id ->
        AlertDialog(
            onDismissRequest = { deleteId = null },
            shape = MaterialTheme.shapes.medium,
            title = { Text("Xóa cuộc trò chuyện?") },
            text = { Text("Tin nhắn trong cuộc trò chuyện này sẽ bị xóa khỏi thiết bị.") },
            confirmButton = {
                TextButton(onClick = { model.delete(id); deleteId = null }) { Text("Xác nhận xóa") }
            },
            dismissButton = { TextButton(onClick = { deleteId = null }) { Text("Hủy") } },
        )
    }
}
