package com.foodsocial.app.features.ai_assistant

internal enum class AiReplyStatus { Sending, Thinking, Failed }

internal data class AiAssistantUiState(
    val conversations: List<AiConversation> = emptyList(),
    val activeId: String? = null,
    val drafts: Map<String?, String> = emptyMap(),
    val replies: Map<String, AiReplyStatus> = emptyMap(),
) {
    val active: AiConversation? get() = conversations.firstOrNull { it.id == activeId }
    val draft: String get() = drafts[activeId].orEmpty()
    val status: AiReplyStatus?
        get() = active?.let { replies[it.id] ?: AiReplyStatus.Failed.takeIf { _ -> it.awaitingReply } }
    val canSend: Boolean get() = validAiPrompt(draft) != null && status == null
}
