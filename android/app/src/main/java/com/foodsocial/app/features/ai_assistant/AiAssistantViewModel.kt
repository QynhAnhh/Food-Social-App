package com.foodsocial.app.features.ai_assistant

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class AiAssistantViewModel(
    private val repository: AiChatRepository,
    private val history: AiChatHistoryStore,
) : ViewModel() {
    var state by mutableStateOf(AiAssistantUiState(conversations = history.load()))
        private set
    private val jobs = mutableMapOf<String, Job>()

    fun type(text: String) {
        state = state.copy(drafts = state.drafts + (state.activeId to text))
    }

    fun newChat() {
        state = state.copy(activeId = null, drafts = state.drafts - null)
    }

    fun open(id: String) {
        if (state.conversations.any { it.id == id }) state = state.copy(activeId = id)
    }

    fun rename(id: String, title: String) {
        val name = title.trim().take(AiTitleLimit)
        if (name.isNotEmpty()) save(state.conversations.map { if (it.id == id) it.copy(title = name) else it })
    }

    fun delete(id: String) {
        jobs.remove(id)?.cancel()
        state = state.copy(
            activeId = state.activeId.takeUnless { it == id },
            drafts = state.drafts - id,
            replies = state.replies - id,
            errors = state.errors - id,
        )
        save(state.conversations.filterNot { it.id == id })
    }

    fun send(text: String = state.draft) {
        val prompt = validAiPrompt(text) ?: return
        if (state.status != null) return
        val previous = state.active
        val id = previous?.id ?: UUID.randomUUID().toString()
        val chat = AiConversation(
            id, previous?.title ?: prompt.lineSequence().first().take(AiTitleLimit),
            previous?.messages.orEmpty() + AiChatMessage(AiRole.User, prompt),
            previous?.apiSessionId,
        )
        state = state.copy(activeId = id, drafts = state.drafts - id - null)
        save(listOf(chat) + state.conversations.filterNot { it.id == id })
        requestReply(chat)
    }

    fun retry() {
        val chat = state.active ?: return
        if (state.status == AiReplyStatus.Failed && validAiPrompt(chat.messages.last().text) != null) {
            requestReply(chat)
        }
    }

    private fun requestReply(chat: AiConversation) {
        setReply(chat.id, AiReplyStatus.Sending)
        state = state.copy(errors = state.errors - chat.id)
        jobs[chat.id] = viewModelScope.launch {
            try {
                delay(160)
                setReply(chat.id, AiReplyStatus.Thinking)
                val reply = repository.reply(AiChatRequest(chat.messages.last().text, chat.apiSessionId))
                save(state.conversations.map {
                    if (it.id == chat.id) it.copy(
                        messages = it.messages + AiChatMessage(AiRole.Assistant, reply.answer, fromApi = true),
                        apiSessionId = reply.sessionId,
                    )
                    else it
                })
                setReply(chat.id, null)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                val message = (error as? AiChatException)?.message ?: "Chưa nhận được câu trả lời."
                state = state.copy(errors = state.errors + (chat.id to message))
                setReply(chat.id, AiReplyStatus.Failed)
            } finally {
                jobs.remove(chat.id)
            }
        }
    }

    private fun setReply(id: String, status: AiReplyStatus?) {
        val replies = if (status == null) state.replies - id else state.replies + (id to status)
        state = state.copy(replies = replies)
    }

    private fun save(chats: List<AiConversation>) {
        state = state.copy(conversations = chats)
        history.save(chats)
    }
}
