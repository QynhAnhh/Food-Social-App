package com.foodsocial.app.features.ai_assistant

internal interface AiChatRepository {
    suspend fun reply(request: AiChatRequest): AiChatResponse
}
