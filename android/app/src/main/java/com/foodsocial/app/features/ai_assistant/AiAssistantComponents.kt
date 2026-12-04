package com.foodsocial.app.features.ai_assistant

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.draw.clip
import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.foodsocial.app.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun AiWelcome(onPrompt: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Chào bạn", style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.primary)
        Text("Tôi là trợ lý nấu ăn CookMate. Hôm nay bạn muốn nấu món gì?",
            style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(4.dp))
        Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AiSuggestion(
                R.drawable.ai_chef, "Hôm nay tôi nên nấu món gì?", "Khám phá",
                onPrompt, Modifier.weight(1f).fillMaxHeight(),
            )
            AiSuggestion(
                R.drawable.ai_ingredients, "Tôi có thể nấu gì từ nguyên liệu đang có?", "Gợi ý món",
                onPrompt, Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun AiSuggestion(artwork: Int, prompt: String, action: String,
                         onPrompt: (String) -> Unit, modifier: Modifier) {
    Card(onClick = { onPrompt(prompt) }, modifier = modifier, shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxHeight().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(
                painterResource(artwork), contentDescription = null,
                modifier = Modifier.fillMaxWidth().height(90.dp).clip(MaterialTheme.shapes.small),
            )
            Text(prompt, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
            Surface(color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer, shape = MaterialTheme.shapes.small) {
                Text(action, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
internal fun AiMessageBubble(message: AiChatMessage) {
    val user = message.role == AiRole.User
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (user) Arrangement.End else Arrangement.Start) {
        if (!user) {
            Image(painterResource(R.drawable.ai_avatar), null, Modifier.size(32.dp).clip(CircleShape))
            Spacer(Modifier.width(8.dp))
        }
        Surface(
            modifier = Modifier.fillMaxWidth(if (user) 0.83f else 0.96f),
            shape = MaterialTheme.shapes.medium,
            color = if (user) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            contentColor = if (user) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
        ) {
            Column(Modifier.padding(12.dp)) {
                if (!user) Text(if (message.fromApi) "CookMate AI" else "CookMate AI · Mẫu",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                if (user) {
                    Text(message.text, style = MaterialTheme.typography.bodyMedium)
                } else {
                    val answer = remember(message.text) {
                        buildAnnotatedString {
                            var start = 0
                            for (bold in aiBoldText.findAll(message.text)) {
                                append(message.text.substring(start, bold.range.first))
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold.groupValues[1]) }
                                start = bold.range.last + 1
                            }
                            append(message.text.substring(start))
                        }
                    }
                    Text(answer, style = MaterialTheme.typography.bodyMedium)
                }
                if (!user) TextButton(onClick = { scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("CookMate AI", message.text))) } }) {
                    Icon(Icons.Rounded.ContentCopy, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sao chép")
                }
            }
        }
    }
}

private val aiBoldText = Regex("\\*\\*([^*\\n]+)\\*\\*")

@Composable
internal fun AiProcessing(status: AiReplyStatus, error: String?, canRetry: Boolean, onRetry: () -> Unit) {
    when (status) {
        AiReplyStatus.Sending -> Text("Đang gửi…", style = MaterialTheme.typography.bodyMedium)
        AiReplyStatus.Thinking -> {
            var dots by remember { mutableIntStateOf(1) }
            LaunchedEffect(Unit) {
                while (true) {
                    delay(350)
                    dots = dots % 3 + 1
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("CookMate AI đang xử lý", style = MaterialTheme.typography.bodyMedium)
                Text(".".repeat(dots), Modifier.clearAndSetSemantics {},
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
        AiReplyStatus.Failed -> {
            Text(error ?: "Chưa nhận được câu trả lời.", color = MaterialTheme.colorScheme.error)
            if (canRetry) TextButton(onClick = onRetry) { Text("Thử lại") }
        }
    }
}
