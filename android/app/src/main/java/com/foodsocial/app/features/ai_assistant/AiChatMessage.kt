package com.foodsocial.app.features.ai_assistant

internal enum class AiRole { User, Assistant }

internal data class AiChatMessage(val role: AiRole, val text: String, val fromApi: Boolean = false)

internal data class AiConversation(
    val id: String,
    val title: String,
    val messages: List<AiChatMessage>,
    val apiSessionId: String? = null,
) {
    val awaitingReply: Boolean get() = messages.lastOrNull()?.role == AiRole.User
}

internal const val AiMessageLimit = 700
internal const val AiTitleLimit = 80
internal val aiSessionIdPattern = Regex("[0-9a-f]{32}")

internal fun validAiPrompt(text: String): String? =
    text.trim().takeIf { it.isNotEmpty() && it.codePointCount(0, it.length) <= AiMessageLimit }
