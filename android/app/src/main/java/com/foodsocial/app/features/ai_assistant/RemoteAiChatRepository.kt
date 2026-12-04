package com.foodsocial.app.features.ai_assistant

import android.util.Log
import com.foodsocial.app.BuildConfig
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.suspendCancellableCoroutine
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONObject

internal data class AiChatRequest(val message: String, val sessionId: String?)

internal data class AiChatResponse(val answer: String, val sessionId: String)

internal class AiChatException(message: String, val sessionExpired: Boolean = false) : Exception(message)

internal class RemoteAiChatRepository(private val baseUrl: String) : AiChatRepository {
    override suspend fun reply(request: AiChatRequest): AiChatResponse {
        if (baseUrl.isBlank()) throw AiChatException("CookMate AI chưa được cấu hình cho bản này.")
        if (validAiPrompt(request.message) == null) {
            throw AiChatException("Hãy nhập câu hỏi từ 1 đến 700 ký tự.")
        }
        return try {
            post(request)
        } catch (error: AiChatException) {
            if (!error.sessionExpired || request.sessionId == null) throw error
            post(request.copy(sessionId = null))
        }
    }

    private suspend fun post(request: AiChatRequest): AiChatResponse =
        suspendCancellableCoroutine { continuation ->
            val json = JSONObject().put("message", request.message)
            request.sessionId?.let { json.put("session_id", it) }
            val call = client.newCall(
                Request.Builder()
                    .url("${baseUrl.trimEnd('/')}/api/v1/chat")
                    .post(json.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                    .build(),
            )
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (BuildConfig.DEBUG && !call.isCanceled()) {
                        Log.d("CookMateAI", "POST /api/v1/chat failed: ${e.javaClass.simpleName}")
                    }
                    continuation.resumeWithException(transportError(e))
                }

                override fun onResponse(call: Call, response: Response) {
                    if (BuildConfig.DEBUG) Log.d("CookMateAI", "POST /api/v1/chat HTTP ${response.code}")
                    continuation.resumeWith(runCatching { response.use(::decode) }.recoverCatching {
                        if (it is IOException) throw transportError(it)
                        throw it
                    })
                }
            })
        }

    private fun decode(response: Response): AiChatResponse {
        val body = response.body?.string().orEmpty()
        if (!response.isSuccessful) {
            val expired = response.code == 404 &&
                runCatching { JSONObject(body).optString("code") }.getOrNull() == "session_not_found"
            val message = when (response.code) {
                404 -> "Phiên trò chuyện không còn khả dụng."
                422 -> "Câu hỏi không hợp lệ. Hãy nhập từ 1 đến 700 ký tự."
                429 -> "CookMate AI đang bận. Hãy thử lại sau."
                503 -> "CookMate AI chưa sẵn sàng. Hãy thử lại sau."
                504 -> "CookMate AI đã hết thời gian trả lời."
                else -> "CookMate AI gặp lỗi khi xử lý câu hỏi."
            }
            throw AiChatException(message, sessionExpired = expired)
        }
        val json = JSONObject(body)
        val answer = json.getString("answer")
        val sessionId = json.getString("session_id")
        if (answer.isBlank() || !aiSessionIdPattern.matches(sessionId)) {
            throw AiChatException("CookMate AI trả về dữ liệu không hợp lệ.")
        }
        val sources = json.getJSONArray("sources")
        val citations = List(sources.length()) { index ->
            val source = sources.getJSONObject(index)
            "${source.getString("citation")} ${source.getString("title")}"
        }
        val text = if (citations.isEmpty()) answer else
            answer + "\n\nNguồn tham khảo\n" + citations.joinToString("\n")
        return AiChatResponse(text, sessionId)
    }

    private fun transportError(error: IOException): AiChatException =
        AiChatException(
            if (error is SocketTimeoutException) "CookMate AI đã hết thời gian trả lời."
            else "Không kết nối được với CookMate AI. Hãy kiểm tra kết nối và thử lại.",
        )

    private companion object {
        val client = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .followRedirects(false)
            .build()
    }
}
