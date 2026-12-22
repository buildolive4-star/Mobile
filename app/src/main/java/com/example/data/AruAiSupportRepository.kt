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

private const val TAG = "AruAiSupport"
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

data class AiSupportTurn(
    val isFromUser: Boolean,
    val text: String
)

sealed interface AiChatUiState {
    data object Idle : AiChatUiState
    data object Loading : AiChatUiState
    data class Streaming(val partialText: String) : AiChatUiState
    data class Error(val message: String) : AiChatUiState
}

/**
 * Gemini AI Support Chat powered by Firebase AI Logic (`Firebase.ai`) and App Check.
 * No API key required. Dynamically applies Admin-configured training prompts as systemInstruction.
 */
class AruAiSupportRepository {

    private var lastSystemInstruction: String? = null
    private var primaryModel: GenerativeModel? = null
    private var fallbackModel: GenerativeModel? = null

    private fun buildSystemInstruction(
        storeName: String,
        adminPrompts: List<String>
    ): String {
        val base = "You are the official live AI support assistant for $storeName laptop repair service. " +
            "Respond helpfully, concisely, and politely in the same language the user writes in (English, Hindi, or Hinglish). " +
            "Guide customers on laptop issues, troubleshooting, bookings, custom problem submission, warranty, complaints, and talking to an approved expert. " +
            "Never invent order IDs, exact prices, or promise unauthorized refunds."
        val cleaned = adminPrompts.map { it.trim() }.filter { it.isNotEmpty() }
        return if (cleaned.isEmpty()) base else {
            buildString {
                appendLine(base)
                appendLine()
                appendLine("Admin Training Instructions:")
                cleaned.forEachIndexed { idx, prompt ->
                    appendLine("${idx + 1}. $prompt")
                }
            }.trim()
        }
    }

    private fun createModel(
        modelName: String,
        level: ThinkingLevel,
        systemInstructionText: String
    ): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = content { text(systemInstructionText) }
        )

    private fun ensureModels(instruction: String): Pair<GenerativeModel, GenerativeModel> {
        val existingPrimary = primaryModel
        val existingFallback = fallbackModel
        if (lastSystemInstruction == instruction && existingPrimary != null && existingFallback != null) {
            return existingPrimary to existingFallback
        }
        val p = createModel("gemini-4-hydrogen", ThinkingLevel.LOW, instruction)
        val f = createModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, instruction)
        lastSystemInstruction = instruction
        primaryModel = p
        fallbackModel = f
        return p to f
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
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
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
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun streamReply(
        storeName: String,
        adminPrompts: List<String>,
        history: List<AiSupportTurn>,
        userMessage: String,
        onPartial: (String) -> Unit
    ): Result<String> {
        val instruction = buildSystemInstruction(storeName, adminPrompts)
        val (primary, fallback) = ensureModels(instruction)
        val chatHistory: List<Content> = history.takeLast(14).map { turn ->
            content(if (turn.isFromUser) "user" else "model") { text(turn.text) }
        }

        return try {
            val fullText = runWithFallback(primary, fallback) { model ->
                val chat = model.startChat(history = chatHistory)
                val accumulated = StringBuilder()
                chat.sendMessageStream(userMessage).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        accumulated.append(delta)
                        onPartial(accumulated.toString())
                    }
                }
                accumulated.toString()
            }
            if (fullText.isBlank()) {
                Result.failure(IllegalStateException("AI returned an empty reply. Please try again."))
            } else {
                Result.success(fullText)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI support chat timed out", e)
            Result.failure(IllegalStateException("AI request timed out. Please try again."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI support chat failed", e)
            Result.failure(e)
        }
    }
}
