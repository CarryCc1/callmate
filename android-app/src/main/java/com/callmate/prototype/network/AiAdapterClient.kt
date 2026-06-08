package com.callmate.prototype.network

import android.util.Base64
import com.callmate.prototype.audio.AudioChunk
import com.callmate.prototype.model.ConversationEvent
import com.callmate.prototype.model.PostCallSummary
import com.callmate.prototype.model.TranscriptSegment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

class AiAdapterException(message: String, cause: Throwable? = null) : Exception(message, cause)

class AiAdapterClient(
    private val baseUrl: String,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val mediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun transcribe(sessionId: String, chunk: AudioChunk): TranscriptSegment? = withContext(Dispatchers.IO) {
        val body = json.encodeToString(
            AsrRequest.serializer(),
            AsrRequest(
                sessionId = sessionId,
                audioBase64 = Base64.encodeToString(chunk.bytes, Base64.NO_WRAP),
                sampleRateHz = chunk.sampleRateHz,
                encoding = chunk.encoding,
                startMs = chunk.startMs,
                endMs = chunk.endMs,
                language = "zh-CN"
            )
        )
        val response = post("/v1/asr", body)
        val parsed = json.decodeFromString(AsrResponse.serializer(), response)
        parsed.segment
    }

    suspend fun detectEvents(segment: TranscriptSegment): List<ConversationEvent> = withContext(Dispatchers.IO) {
        val body = json.encodeToString(EventRequest.serializer(), EventRequest(segment))
        val response = post("/v1/events", body)
        json.decodeFromString(ListSerializer(ConversationEvent.serializer()), response)
    }

    suspend fun summarize(
        sessionId: String,
        transcript: List<TranscriptSegment>,
        events: List<ConversationEvent>
    ): PostCallSummary = withContext(Dispatchers.IO) {
        val body = json.encodeToString(SummaryRequest.serializer(), SummaryRequest(sessionId, transcript, events))
        val response = post("/v1/summary", body)
        json.decodeFromString(PostCallSummary.serializer(), response)
    }

    private fun post(path: String, body: String): String {
        val request = Request.Builder()
            .url(baseUrl.trimEnd('/') + path)
            .post(body.toRequestBody(mediaType))
            .build()
        return try {
            httpClient.newCall(request).execute().use { response ->
                val payload = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    throw AiAdapterException("AI adapter request failed: ${response.code}")
                }
                payload
            }
        } catch (e: AiAdapterException) {
            throw e
        } catch (e: Exception) {
            throw AiAdapterException("AI adapter unavailable", e)
        }
    }
}

@Serializable
private data class AsrRequest(
    val sessionId: String,
    val audioBase64: String,
    val sampleRateHz: Int,
    val encoding: String,
    val startMs: Long,
    val endMs: Long,
    val language: String
)

@Serializable
private data class AsrResponse(
    val segment: TranscriptSegment? = null,
    val noSpeech: Boolean = false
)

@Serializable
private data class EventRequest(
    val segment: TranscriptSegment
)

@Serializable
private data class SummaryRequest(
    val sessionId: String,
    val transcript: List<TranscriptSegment>,
    val events: List<ConversationEvent>
)
