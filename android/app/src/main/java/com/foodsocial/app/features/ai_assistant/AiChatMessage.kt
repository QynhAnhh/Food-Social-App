package com.foodsocial.app.features.ai_assistant

internal enum class AiRole { User, Assistant }

internal data class AiChatMessage(val role: AiRole, val text: String)

internal data class AiConversation(
    val id: String,
    val title: String,
    val messages: List<AiChatMessage>,
) {
    val awaitingReply: Boolean get() = messages.lastOrNull()?.role == AiRole.User
}

internal const val AiMessageLimit = 2000
internal const val AiTitleLimit = 80

internal fun validAiPrompt(text: String): String? =
    text.trim().takeIf { it.isNotEmpty() && it.length <= AiMessageLimit }
