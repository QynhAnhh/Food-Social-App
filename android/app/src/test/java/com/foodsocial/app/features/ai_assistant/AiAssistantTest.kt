package com.foodsocial.app.features.ai_assistant

import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class AiAssistantTest {
    @Test
    fun emptyAndOversizePromptsAreRejected() {
        assertNull(validAiPrompt(" \n "))
        assertNull(validAiPrompt("x".repeat(AiMessageLimit + 1)))
        assertEquals("Món gì?", validAiPrompt("  Món gì?  "))
        val unicodePrompt = "🍅".repeat(AiMessageLimit)
        assertEquals(unicodePrompt, validAiPrompt(unicodePrompt))
        assertNull(validAiPrompt(unicodePrompt + "🍳"))
    }

    @Test
    fun pendingConversationRestoredFromDiskCanRetry() {
        val chat = AiConversation("one", "Món thử", listOf(AiChatMessage(AiRole.User, "Món gì?")))
        val initial = AiAssistantUiState(listOf(chat), activeId = chat.id, drafts = mapOf(chat.id to "Món tiếp theo"))
        assertEquals(AiReplyStatus.Failed, initial.status)
        assertFalse(initial.canSend)
        assertEquals(AiReplyStatus.Thinking, initial.copy(replies = mapOf(chat.id to AiReplyStatus.Thinking)).status)
        val replied = chat.copy(messages = chat.messages + AiChatMessage(AiRole.Assistant, "Công thức"))
        assertTrue(initial.copy(conversations = listOf(replied)).canSend)
    }

    @Test
    fun mockProvidesFormattedRecipeAndIngredientPrompt() = runBlocking {
        val repository = MockAiChatRepository(responseDelayMillis = 0)
        val response = repository.reply(listOf(AiChatMessage(AiRole.User, "Hôm nay tôi nên nấu món gì?")))
        assertTrue(response.contains("Nguyên liệu\n• "))
        assertTrue(response.contains("Cách làm\n1. "))
        val followUp = repository.reply(listOf(AiChatMessage(AiRole.User, "Tôi có thể nấu gì từ nguyên liệu đang có?")))
        assertTrue(followUp.contains("Bạn đang có nguyên liệu nào?"))
    }
}
