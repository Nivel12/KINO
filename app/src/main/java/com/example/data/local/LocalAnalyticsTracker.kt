package com.example.data.local

import com.example.data.remote.MovieAnalyticsSummary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Lightweight on-device session telemetry collector (zero PII, no background beacons).
 * Feeds the Admin Analytics view and mirrors events to Firestore when a user is signed in.
 */
object LocalAnalyticsTracker {
    private val summaries = MutableStateFlow<Map<String, MovieAnalyticsSummary>>(emptyMap())
    val sessionSummaries: StateFlow<Map<String, MovieAnalyticsSummary>> = summaries.asStateFlow()

    fun recordView(movieId: String, movieTitle: String) {
        summaries.update { current ->
            val prev = current[movieId] ?: MovieAnalyticsSummary(movieId, movieTitle, 0, 0, 0L, 0)
            current + (movieId to prev.copy(movieTitle = movieTitle, views = prev.views + 1))
        }
    }

    fun recordBuffer(movieId: String, movieTitle: String, durationMs: Long) {
        summaries.update { current ->
            val prev = current[movieId] ?: MovieAnalyticsSummary(movieId, movieTitle, 0, 0, 0L, 0)
            current + (
                movieId to prev.copy(
                    movieTitle = movieTitle,
                    bufferCount = prev.bufferCount + 1,
                    totalBufferMs = prev.totalBufferMs + durationMs.coerceAtLeast(0L),
                )
            )
        }
    }

    fun recordError(movieId: String, movieTitle: String) {
        summaries.update { current ->
            val prev = current[movieId] ?: MovieAnalyticsSummary(movieId, movieTitle, 0, 0, 0L, 0)
            current + (movieId to prev.copy(movieTitle = movieTitle, errorCount = prev.errorCount + 1))
        }
    }

    fun clear() {
        summaries.value = emptyMap()
    }
}
