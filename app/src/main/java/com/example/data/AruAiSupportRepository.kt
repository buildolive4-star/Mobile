package com.example.data

import android.util.Log
import com.example.BuildConfig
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.util.concurrent.TimeUnit

private const val TAG = "AruAiSupport"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val GEMINI_API_MODELS = listOf(
    "gemini-3.5-flash-lite",
    "gemini-4-hydrogen",
    "gemini-3.8-flash",
    "gemini-2.5-flash"
)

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
 * Full-featured Gemini AI Support Repository:
 * - Uses BuildConfig.GEMINI_API_KEY directly with Gemini Developer API (SSE streaming + unary fallback)
 *   when configured (e.g. via GitHub Secrets / .env).
 * - Automatically falls back to Firebase AI Logic (`Firebase.ai`) when GEMINI_API_KEY is not set.
 * - Dynamically injects Admin Training Prompts AND live store catalog/pricing/offers context.
 */
class AruAiSupportRepository {

    private val httpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    private var lastSystemInstruction: String? = null
    private var primaryModel: GenerativeModel? = null
    private var fallbackModel: GenerativeModel? = null
    @Volatile
    private var cachedWorkingApiModel: String? = null

    fun isApiKeyConfigured(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY.trim()
        return key.isNotEmpty() &&
            key != "GEMINI_API_KEY_DEFAULT_VALUE" &&
            key != "MY_GEMINI_API_KEY"
    }

    private fun resolvedApiKey(): String = BuildConfig.GEMINI_API_KEY.trim()

    private fun buildSystemInstruction(
        storeName: String,
        storeContext: String,
        adminPrompts: List<String>
    ): String {
        val cleanStore = storeName.ifBlank { "ARU" }
        val base = "You are the official live AI support assistant for $cleanStore Laptop & Mobile Care. " +
            "Reply helpfully, clearly, and politely in the EXACT language/style the user uses (English, Hindi, or Hinglish). " +
            "Give practical laptop troubleshooting steps, recommend relevant services from the live catalog below, mention real coupon offers or warranty when relevant, and guide users on custom problem booking or expert support. " +
            "Keep answers concise and easy to read on mobile (short paragraphs or clean bullet points). " +
            "Never invent order IDs, fake prices not listed below, or promise unauthorized refunds."

        val cleanedPrompts = adminPrompts.map { it.trim() }.filter { it.isNotEmpty() }
        return buildString {
            appendLine(base)
            if (storeContext.isNotBlank()) {
                appendLine()
                appendLine("Live Store Catalog, Offers & Policies:")
                appendLine(storeContext.trim())
            }
            if (cleanedPrompts.isNotEmpty()) {
                appendLine()
                appendLine("Admin Training Instructions (Follow Strictly):")
                cleanedPrompts.forEachIndexed { idx, prompt ->
                    appendLine("${idx + 1}. $prompt")
                }
            }
        }.trim()
    }

    private fun createFirebaseModel(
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

    private fun ensureFirebaseModels(instruction: String): Pair<GenerativeModel, GenerativeModel> {
        val existingPrimary = primaryModel
        val existingFallback = fallbackModel
        if (lastSystemInstruction == instruction && existingPrimary != null && existingFallback != null) {
            return existingPrimary to existingFallback
        }
        val p = createFirebaseModel("gemini-4-hydrogen", ThinkingLevel.LOW, instruction)
        val f = createFirebaseModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL, instruction)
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
            Log.w(TAG, "Primary Firebase AI model timed out; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary Firebase AI model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun buildRestPayload(
        instruction: String,
        history: List<AiSupportTurn>,
        userMessage: String
    ): String {
        val root = JSONObject()
        root.put(
            "systemInstruction",
            JSONObject().put(
                "parts",
                JSONArray().put(JSONObject().put("text", instruction))
            )
        )
        val contents = JSONArray()
        history.takeLast(14).forEach { turn ->
            contents.put(
                JSONObject()
                    .put("role", if (turn.isFromUser) "user" else "model")
                    .put("parts", JSONArray().put(JSONObject().put("text", turn.text)))
            )
        }
        contents.put(
            JSONObject()
                .put("role", "user")
                .put("parts", JSONArray().put(JSONObject().put("text", userMessage)))
        )
        root.put("contents", contents)
        root.put(
            "generationConfig",
            JSONObject()
                .put("temperature", 0.7)
                .put("maxOutputTokens", 1024)
        )
        return root.toString()
    }

    private fun extractGeminiText(jsonBody: String): String {
        return runCatching {
            val obj = JSONObject(jsonBody)
            val candidates = obj.optJSONArray("candidates") ?: return ""
            if (candidates.length() == 0) return ""
            val parts = candidates.getJSONObject(0)
                .optJSONObject("content")
                ?.optJSONArray("parts") ?: return ""
            buildString {
                for (i in 0 until parts.length()) {
                    val t = parts.getJSONObject(i).optString("text", "")
                    if (t.isNotEmpty()) append(t)
                }
            }
        }.getOrDefault("")
    }

    private fun extractGeminiError(code: Int, rawBody: String): String {
        val parsedMsg = runCatching {
            JSONObject(rawBody).optJSONObject("error")?.optString("message", "")
        }.getOrNull().orEmpty()
        return if (parsedMsg.isNotBlank()) "Gemini API ($code): $parsedMsg"
        else "Gemini API error HTTP $code"
    }

    private fun discoverAvailableGeminiModels(apiKey: String): List<String> {
        return runCatching {
            val url = "https://generativelanguage.googleapis.com/v1beta/models?key=$apiKey"
            val req = Request.Builder().url(url).get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                val raw = resp.body?.string().orEmpty()
                val modelsArr = JSONObject(raw).optJSONArray("models") ?: return emptyList()
                val candidates = mutableListOf<String>()
                for (i in 0 until modelsArr.length()) {
                    val item = modelsArr.optJSONObject(i) ?: continue
                    val rawName = item.optString("name", "")
                    val shortName = rawName.removePrefix("models/").trim()
                    if (shortName.isEmpty() || !shortName.contains("gemini", ignoreCase = true)) continue
                    val lower = shortName.lowercase()
                    if (
                        "embedding" in lower || "imagen" in lower || "veo" in lower ||
                        "tts" in lower || "robotics" in lower || "aqa" in lower ||
                        "bisect" in lower || "learnlm" in lower || "native-audio" in lower ||
                        "computer-use" in lower
                    ) continue
                    val methods = item.optJSONArray("supportedGenerationMethods") ?: continue
                    var supportsGen = false
                    for (m in 0 until methods.length()) {
                        if (methods.optString(m) == "generateContent") {
                            supportsGen = true
                            break
                        }
                    }
                    if (supportsGen) candidates.add(shortName)
                }
                candidates.sortedWith(
                    compareBy<String>(
                        { if ("flash-lite" in it.lowercase()) 0 else if ("flash" in it.lowercase()) 1 else 2 },
                        { if ("latest" in it.lowercase() || "preview" in it.lowercase()) 1 else 0 }
                    )
                )
            }
        }.getOrDefault(emptyList())
    }

    private suspend fun trySingleGeminiModel(
        model: String,
        apiKey: String,
        payloadJson: String,
        onPartial: suspend (String) -> Unit
    ): Result<String> {
        val mediaType = "application/json; charset=utf-8".toMediaType()
        var lastError: Exception? = null

        val streamUrl =
            "https://generativelanguage.googleapis.com/v1beta/models/$model:streamGenerateContent?alt=sse&key=$apiKey"
        val streamReq = Request.Builder()
            .url(streamUrl)
            .post(payloadJson.toRequestBody(mediaType))
            .header("Accept", "text/event-stream")
            .build()

        try {
            httpClient.newCall(streamReq).execute().use { resp ->
                val bodyStream = resp.body
                if (resp.isSuccessful && bodyStream != null) {
                    val accumulated = StringBuilder()
                    BufferedReader(InputStreamReader(bodyStream.byteStream())).use { reader ->
                        var line: String?
                        while (reader.readLine().also { line = it } != null) {
                            currentCoroutineContext().ensureActive()
                            val trimmed = line?.trim().orEmpty()
                            if (trimmed.startsWith("data:")) {
                                val jsonPart = trimmed.removePrefix("data:").trim()
                                if (jsonPart.isNotEmpty() && jsonPart != "[DONE]") {
                                    val chunkText = extractGeminiText(jsonPart)
                                    if (chunkText.isNotEmpty()) {
                                        accumulated.append(chunkText)
                                        onPartial(accumulated.toString())
                                    }
                                }
                            }
                        }
                    }
                    val finalStreamed = accumulated.toString().trim()
                    if (finalStreamed.isNotEmpty()) {
                        return Result.success(finalStreamed)
                    }
                } else {
                    val errBody = bodyStream?.string().orEmpty()
                    val msg = extractGeminiError(resp.code, errBody)
                    Log.w(TAG, "Stream failed on $model: $msg")
                    if (errBody.contains("API_KEY_INVALID", ignoreCase = true) ||
                        errBody.contains("API key not valid", ignoreCase = true)
                    ) {
                        throw IllegalStateException("Invalid GEMINI_API_KEY. Please check your Gemini secret.")
                    }
                    lastError = IllegalStateException(msg)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e.message?.contains("Invalid GEMINI_API_KEY", ignoreCase = true) == true) {
                throw e
            }
            lastError = e
            Log.w(TAG, "SSE exception on $model, attempting unary fallback", e)
        }

        val unaryUrl =
            "https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey"
        val unaryReq = Request.Builder()
            .url(unaryUrl)
            .post(payloadJson.toRequestBody(mediaType))
            .build()
        try {
            httpClient.newCall(unaryReq).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (resp.isSuccessful) {
                    val text = extractGeminiText(raw).trim()
                    if (text.isNotEmpty()) {
                        return Result.success(text)
                    }
                } else {
                    val msg = extractGeminiError(resp.code, raw)
                    Log.w(TAG, "Unary failed on $model: $msg")
                    lastError = IllegalStateException(msg)
                    if (raw.contains("API_KEY_INVALID", ignoreCase = true) ||
                        raw.contains("API key not valid", ignoreCase = true)
                    ) {
                        throw IllegalStateException("Invalid GEMINI_API_KEY. Please check your Gemini secret.")
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (e.message?.contains("Invalid GEMINI_API_KEY", ignoreCase = true) == true) {
                throw e
            }
            lastError = e
        }
        return Result.failure(lastError ?: IllegalStateException("Model $model failed"))
    }

    private suspend fun callGeminiApiWithKey(
        apiKey: String,
        instruction: String,
        history: List<AiSupportTurn>,
        userMessage: String,
        onPartial: suspend (String) -> Unit
    ): String = withContext(Dispatchers.IO) {
        val payloadJson = buildRestPayload(instruction, history, userMessage)
        val initialModels = (listOfNotNull(cachedWorkingApiModel) + GEMINI_API_MODELS).distinct()
        var lastError: Throwable? = null

        for (model in initialModels) {
            currentCoroutineContext().ensureActive()
            val attempt = trySingleGeminiModel(model, apiKey, payloadJson, onPartial)
            if (attempt.isSuccess) {
                cachedWorkingApiModel = model
                return@withContext attempt.getOrThrow()
            }
            lastError = attempt.exceptionOrNull()
        }

        // Auto-discover available generateContent models for this API key if initial list missed active version
        val discovered = discoverAvailableGeminiModels(apiKey).filterNot { it in initialModels }
        for (model in discovered.take(5)) {
            currentCoroutineContext().ensureActive()
            Log.i(TAG, "Trying auto-discovered Gemini model: $model")
            val attempt = trySingleGeminiModel(model, apiKey, payloadJson, onPartial)
            if (attempt.isSuccess) {
                cachedWorkingApiModel = model
                return@withContext attempt.getOrThrow()
            }
            lastError = attempt.exceptionOrNull()
        }

        throw (lastError ?: IllegalStateException("Could not reach Gemini AI right now."))
    }

    suspend fun streamReply(
        storeName: String,
        storeContext: String,
        adminPrompts: List<String>,
        history: List<AiSupportTurn>,
        userMessage: String,
        onPartial: suspend (String) -> Unit
    ): Result<String> {
        val instruction = buildSystemInstruction(storeName, storeContext, adminPrompts)

        if (isApiKeyConfigured()) {
            return try {
                val reply = withTimeout(50_000L) {
                    callGeminiApiWithKey(
                        apiKey = resolvedApiKey(),
                        instruction = instruction,
                        history = history,
                        userMessage = userMessage,
                        onPartial = onPartial
                    )
                }
                if (reply.isBlank()) {
                    Result.failure(IllegalStateException("Gemini returned an empty reply. Please try again."))
                } else {
                    Result.success(reply)
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini REST API timed out", e)
                Result.failure(IllegalStateException("AI request timed out. Please check internet & try again."))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini REST API failed", e)
                Result.failure(e)
            }
        }

        // Fallback to Firebase AI Logic if GEMINI_API_KEY was not embedded at build time
        val (primary, fallback) = ensureFirebaseModels(instruction)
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
