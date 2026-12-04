package com.foodsocial.app.features.ai_assistant

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class RemoteAiChatRepositoryAuthTest {
    private val ok = AiChatResponse("Trả lời", "a".repeat(32))

    @Test
    fun sendsCurrentFirebaseTokenWithRequest() = runBlocking {
        val sentTokens = mutableListOf<String?>()
        val repository = RemoteAiChatRepository(
            baseUrl = "https://ai.example.com",
            tokenProvider = { force -> if (force) "fresh-token" else "cached-token" },
            transport = { _, token -> sentTokens += token; ok },
        )

        repository.reply(AiChatRequest("Món gì?", null))

        assertEquals(listOf<String?>("cached-token"), sentTokens)
    }

    @Test
    fun refreshesTokenOnceAfterUnauthorized() = runBlocking {
        val sentTokens = mutableListOf<String?>()
        val repository = RemoteAiChatRepository(
            baseUrl = "https://ai.example.com",
            tokenProvider = { force -> if (force) "fresh-token" else "expired-token" },
            transport = { _, token ->
                sentTokens += token
                if (token == "expired-token") throw AiChatException("401", unauthorized = true)
                ok
            },
        )

        val response = repository.reply(AiChatRequest("Món gì?", null))

        assertEquals(ok, response)
        assertEquals(listOf<String?>("expired-token", "fresh-token"), sentTokens)
    }

    @Test
    fun guestWithoutTokenGetsLoginMessageWithoutRetry() = runBlocking {
        var calls = 0
        val repository = RemoteAiChatRepository(
            baseUrl = "https://ai.example.com",
            tokenProvider = { null },
            transport = { _, token ->
                calls++
                assertEquals(null, token)
                throw AiChatException("Vui lòng đăng nhập", unauthorized = true)
            },
        )

        try {
            repository.reply(AiChatRequest("Món gì?", null))
            fail("Expected AiChatException")
        } catch (error: AiChatException) {
            assertTrue(error.unauthorized)
        }
        assertEquals(1, calls)
    }

    @Test
    fun blankBaseUrlFailsFastWithoutCallingTransport() = runBlocking {
        val repository = RemoteAiChatRepository(
            baseUrl = "",
            tokenProvider = { fail("token should not be requested"); null },
            transport = { _, _ -> fail("transport should not be called"); ok },
        )

        try {
            repository.reply(AiChatRequest("Món gì?", null))
            fail("Expected AiChatException")
        } catch (error: AiChatException) {
            assertTrue(error.message!!.contains("chưa được cấu hình"))
        }
    }
}
