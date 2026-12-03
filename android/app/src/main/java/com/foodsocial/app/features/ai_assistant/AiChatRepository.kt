package com.foodsocial.app.features.ai_assistant

import com.foodsocial.app.data.local.sampleRecipes
import com.foodsocial.app.domain.model.searchableText
import kotlinx.coroutines.delay

internal interface AiChatRepository {
    suspend fun reply(messages: List<AiChatMessage>): String
}

internal class MockAiChatRepository(private val responseDelayMillis: Long = 1200) : AiChatRepository {
    override suspend fun reply(messages: List<AiChatMessage>): String {
        delay(responseDelayMillis)
        val prompt = searchableText(messages.lastOrNull { it.role == AiRole.User }?.text.orEmpty())
        val tomatoTofu = sampleRecipes.first { it.id == "tomato-tofu" }
        val recipe = when {
            "nguyen lieu dang co" in prompt -> return "Bạn đang có nguyên liệu nào? Hãy nhập tên, ví dụ: đậu hũ và cà chua. Bản mẫu dùng một số công thức có sẵn trong ứng dụng."
            "dau hu" in prompt || "ca chua" in prompt || "nen nau mon gi" in prompt -> tomatoTofu
            else -> return "Hãy thử hỏi về món đậu hũ sốt cà chua hoặc cho biết nguyên liệu bạn đang có."
        }
        return buildString {
            appendLine(recipe.title)
            appendLine()
            appendLine("Nguyên liệu")
            recipe.ingredients.forEach { appendLine("• ${it.name} · ${it.amount}") }
            appendLine()
            appendLine("Cách làm")
            recipe.steps.forEachIndexed { index, step -> appendLine("${index + 1}. $step") }
        }.trimEnd()
    }
}
