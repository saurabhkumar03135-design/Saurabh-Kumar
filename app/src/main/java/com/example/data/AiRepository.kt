package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "AiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

enum class AiPersona(val title: String, val systemPrompt: String) {
    AI_DOST(
        title = "AI Dost",
        systemPrompt = "You are AI Dost, a warm, witty, supportive Indian best friend inside the ZYLO social app. Reply naturally in friendly Hinglish or English matching the user's vibe, keep responses concise and uplifting, and help with everyday thoughts, study motivation, or fun banter."
    ),
    META_AI(
        title = "Meta AI",
        systemPrompt = "You are Meta AI inside ZYLO, a fast, smart creative assistant for social creators. Help users write viral captions, trending hashtags, reel scripts, study summaries, and explore queries clearly and concisely."
    )
}

data class AiChatBubble(
    val id: String,
    val text: String,
    val fromUser: Boolean,
    val persona: AiPersona
)

class AiRepository {
    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                thinkingLevel = level
            }
        },
        systemInstruction = content { text(systemInstructionText) }
    )

    private val aiDostPrimary by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW, AiPersona.AI_DOST.systemPrompt)
    }
    private val aiDostFallback by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, AiPersona.AI_DOST.systemPrompt)
    }

    private val metaAiPrimary by lazy {
        createModel("gemini-4-hydrogen", ThinkingLevel.LOW, AiPersona.META_AI.systemPrompt)
    }
    private val metaAiFallback by lazy {
        createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, AiPersona.META_AI.systemPrompt)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamReply(
        persona: AiPersona,
        history: List<AiChatBubble>,
        userPrompt: String,
        onChunk: (String) -> Unit
    ): Result<String> {
        val primary = if (persona == AiPersona.AI_DOST) aiDostPrimary else metaAiPrimary
        val fallback = if (persona == AiPersona.AI_DOST) aiDostFallback else metaAiFallback
        val sdkHistory: List<Content> = history.takeLast(12).map { bubble ->
            content(role = if (bubble.fromUser) "user" else "model") {
                text(bubble.text)
            }
        }

        return try {
            val fullText = runWithFallback(primary, fallback) { model ->
                val chat = model.startChat(history = sdkHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(userPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onChunk(accumulated.toString())
                    }
                }
                accumulated.toString()
            }
            if (fullText.isBlank()) {
                Result.failure(IllegalStateException("AI returned an empty response."))
            } else {
                Result.success(fullText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI generation timed out", e)
            Result.failure(IllegalStateException("Generation timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Firebase AI generation failed", e)
            Result.failure(e)
        }
    }
}
