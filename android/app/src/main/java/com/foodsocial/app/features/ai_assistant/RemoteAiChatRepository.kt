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

internal class AiChatException(
    message: String,
    val sessionExpired: Boolean = false,
    val unauthorized: Boolean = false,
) : Exception(message)

/**
 * Cung cấp Firebase ID Token cho CookMate AI (bản deploy yêu cầu `Authorization: Bearer <idToken>`).
 * `forceRefresh = true` được dùng khi server trả 401 để lấy token mới và thử lại 1 lần.
 */
internal typealias AiTokenProvider = suspend (forceRefresh: Boolean) -> String?

/** Tạo request POST /api/v1/chat (tách riêng để kiểm thử header/body mà không cần mạng). */
internal fun buildAiChatHttpRequest(baseUrl: String, request: AiChatRequest, idToken: String?): Request {
    val json = JSONObject().put("message", request.message)
    request.sessionId?.let { json.put("session_id", it) }
    return Request.Builder()
        .url("${baseUrl.trimEnd('/')}/api/v1/chat")
        .apply { if (!idToken.isNullOrBlank()) header("Authorization", "Bearer $idToken") }
        .post(json.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
        .build()
}

internal class RemoteAiChatRepository(
    private val baseUrl: String,
    private val tokenProvider: AiTokenProvider = { null },
    transport: (suspend (AiChatRequest, String?) -> AiChatResponse)? = null,
) : AiChatRepository {
    private val send: suspend (AiChatRequest, String?) -> AiChatResponse = transport ?: ::post
    override suspend fun reply(request: AiChatRequest): AiChatResponse {
        if (baseUrl.isBlank()) throw AiChatException("CookMate AI chưa được cấu hình cho bản này.")
        if (validAiPrompt(request.message) == null) {
            throw AiChatException("Hãy nhập câu hỏi từ 1 đến 700 ký tự.")
        }
        return try {
            postAuthorized(request)
        } catch (error: AiChatException) {
            if (!error.sessionExpired || request.sessionId == null) throw error
            postAuthorized(request.copy(sessionId = null))
        }
    }

    private suspend fun postAuthorized(request: AiChatRequest): AiChatResponse {
        val token = tokenProvider(false)
        return try {
            send(request, token)
        } catch (error: AiChatException) {
            if (!error.unauthorized || token == null) throw error
            // Token có thể vừa hết hạn: làm mới và thử lại đúng 1 lần
            val refreshed = tokenProvider(true) ?: throw error
            send(request, refreshed)
        }
    }

    private suspend fun post(request: AiChatRequest, idToken: String?): AiChatResponse =
        suspendCancellableCoroutine { continuation ->
            val call = client.newCall(buildAiChatHttpRequest(baseUrl, request, idToken))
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
                401 -> "Vui lòng đăng nhập bằng Google để sử dụng CookMate AI."
                404 -> "Phiên trò chuyện không còn khả dụng."
                422 -> "Câu hỏi không hợp lệ. Hãy nhập từ 1 đến 700 ký tự."
                429 -> "CookMate AI đang bận. Hãy thử lại sau."
                503 -> "CookMate AI chưa sẵn sàng. Hãy thử lại sau."
                504 -> "CookMate AI đã hết thời gian trả lời."
                else -> "CookMate AI gặp lỗi khi xử lý câu hỏi."
            }
            throw AiChatException(message, sessionExpired = expired, unauthorized = response.code == 401)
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
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(false)
            .followRedirects(false)
            .build()
    }
}
