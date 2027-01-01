package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.Movie
import com.example.data.model.Novel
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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiConciergeViewModel"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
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

enum class ChatRole {
    USER,
    MODEL,
}

data class AiChatMessage(
    val id: String,
    val role: ChatRole,
    val text: String,
)

sealed interface AiResponseState {
    data object Idle : AiResponseState
    data object Loading : AiResponseState
    data class Streaming(val text: String) : AiResponseState
    data class Success(val text: String) : AiResponseState
    data class Error(val message: String) : AiResponseState
}

data class AiConciergeUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val responseState: AiResponseState = AiResponseState.Idle,
    val lastFailedPrompt: String? = null,
)

/**
 * Multi-turn Gemini concierge backed by Firebase AI Logic with explicit thinkingConfig,
 * streaming responses, split-timeout failover, and transparent error reporting.
 */
class AiConciergeViewModel : ViewModel() {

    private var catalogSummary: String = ""
    private var messageCounter: Long = 0L

    private val conversationHistory = mutableListOf<Content>()

    private val _uiState = MutableStateFlow(AiConciergeUiState())
    val uiState: StateFlow<AiConciergeUiState> = _uiState.asStateFlow()

    private fun buildSystemInstruction(): Content {
        val base = buildString {
            append(
                "You are Kino AI, a concise and warm film and ebook concierge inside the Kino Android app. " +
                    "Help users choose free, legally licensed movies to stream or public-domain ebooks to read, " +
                    "compare titles, explain themes, or summarize chapters without spoiling endings unless asked. " +
                    "Keep answers focused, clear, and easy to scan on mobile (usually under 160 words). " +
                    "Never invent titles as being inside Kino's library unless listed below; if asked about something outside, say so clearly.",
            )
            if (catalogSummary.isNotBlank()) {
                append("\n\nAvailable Kino catalog:\n")
                append(catalogSummary)
            }
        }
        return content { text(base) }
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = buildSystemInstruction(),
        )

    private var primaryModelRef: GenerativeModel? = null
    private var fallbackModelRef: GenerativeModel? = null

    private val primaryModel: GenerativeModel
        get() = primaryModelRef ?: createModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW).also {
            primaryModelRef = it
        }

    private val fallbackModel: GenerativeModel
        get() = fallbackModelRef ?: createModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL).also {
            fallbackModelRef = it
        }

    fun updateCatalogContext(movies: List<Movie>, novels: List<Novel>) {
        val movieLines = movies.take(24).joinToString("\n") { movie ->
            val mins = (movie.durationMs / 60_000L).coerceAtLeast(1L)
            val genres = movie.genres.joinToString(", ") { it.label }
            "- Movie: ${movie.title} (${movie.year}, ${mins} min, $genres) — ${movie.director}"
        }
        val novelLines = novels.take(24).joinToString("\n") { novel ->
            val genres = novel.genres.joinToString(", ") { it.label }
            "- Ebook: ${novel.title} by ${novel.author} ($genres, ${novel.chapterCount} chapters)"
        }
        val nextSummary = buildString {
            if (movieLines.isNotBlank()) appendLine(movieLines)
            if (novelLines.isNotBlank()) append(novelLines)
        }.trim()

        if (nextSummary != catalogSummary) {
            catalogSummary = nextSummary
            // Rebuild lazily on next call so updated catalog is injected into systemInstruction
            primaryModelRef = null
            fallbackModelRef = null
        }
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
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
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
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun sendMessage(rawPrompt: String) {
        val prompt = rawPrompt.trim()
        if (prompt.isEmpty()) return
        val activeState = _uiState.value.responseState
        if (activeState is AiResponseState.Loading || activeState is AiResponseState.Streaming) return

        val userMsg = AiChatMessage(
            id = "u_${++messageCounter}",
            role = ChatRole.USER,
            text = prompt,
        )
        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMsg,
                responseState = AiResponseState.Loading,
                lastFailedPrompt = null,
            )
        }
        streamReplyFor(prompt)
    }

    fun retryLastMessage() {
        val prompt = _uiState.value.lastFailedPrompt ?: return
        val activeState = _uiState.value.responseState
        if (activeState is AiResponseState.Loading || activeState is AiResponseState.Streaming) return

        _uiState.update { state ->
            state.copy(
                responseState = AiResponseState.Loading,
                lastFailedPrompt = null,
            )
        }
        streamReplyFor(prompt)
    }

    fun clearConversation() {
        conversationHistory.clear()
        _uiState.value = AiConciergeUiState()
    }

    private fun streamReplyFor(prompt: String) {
        viewModelScope.launch {
            try {
                val historySnapshot = conversationHistory.toList()
                val fullReply = runWithFallback { model ->
                    _uiState.update { it.copy(responseState = AiResponseState.Loading) }
                    val chat = model.startChat(history = historySnapshot)
                    val accumulated = StringBuilder()
                    chat.sendMessageStream(prompt).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            accumulated.append(delta)
                            _uiState.update {
                                it.copy(responseState = AiResponseState.Streaming(accumulated.toString()))
                            }
                        }
                    }
                    accumulated.toString().trim()
                }

                if (fullReply.isNotBlank()) {
                    conversationHistory.add(content("user") { text(prompt) })
                    conversationHistory.add(content("model") { text(fullReply) })
                    val modelMsg = AiChatMessage(
                        id = "m_${++messageCounter}",
                        role = ChatRole.MODEL,
                        text = fullReply,
                    )
                    _uiState.update { state ->
                        state.copy(
                            messages = state.messages + modelMsg,
                            responseState = AiResponseState.Success(fullReply),
                            lastFailedPrompt = null,
                        )
                    }
                } else {
                    _uiState.update { state ->
                        state.copy(
                            responseState = AiResponseState.Error("Gemini returned an empty response. Please try again."),
                            lastFailedPrompt = prompt,
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini streaming timed out after fallback attempt", e)
                _uiState.update { state ->
                    state.copy(
                        responseState = AiResponseState.Error("Request timed out. Check your connection and try again."),
                        lastFailedPrompt = prompt,
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                _uiState.update { state ->
                    state.copy(
                        responseState = AiResponseState.Error(
                            e.localizedMessage ?: "Unable to reach Kino AI right now.",
                        ),
                        lastFailedPrompt = prompt,
                    )
                }
            }
        }
    }
}
