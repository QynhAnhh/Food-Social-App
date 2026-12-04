package com.foodsocial.app.features.ai_assistant

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

internal class AiChatHistoryStore(private val preferences: SharedPreferences) {
    fun load(): List<AiConversation> {
        val array = runCatching { JSONArray(preferences.getString("history", "[]")) }.getOrNull()
            ?: return emptyList()
        return List(array.length()) { index ->
            runCatching {
                val item = array.getJSONObject(index)
                val messages = item.getJSONArray("messages")
                AiConversation(item.getString("id"), item.getString("title"), List(messages.length()) { i ->
                    val message = messages.getJSONObject(i)
                    AiChatMessage(AiRole.valueOf(message.getString("role")), message.getString("text"))
                })
            }.getOrNull()
        }.filterNotNull()
    }

    fun save(conversations: List<AiConversation>) {
        val array = JSONArray()
        conversations.forEach { chat ->
            val messages = JSONArray()
            chat.messages.forEach { message ->
                messages.put(JSONObject().put("role", message.role.name).put("text", message.text))
            }
            array.put(JSONObject().put("id", chat.id).put("title", chat.title).put("messages", messages))
        }
        preferences.edit().putString("history", array.toString()).apply()
    }
}
