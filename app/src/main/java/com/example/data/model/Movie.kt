package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class Genre(val label: String) {
    ALL("All"),
    SCI_FI("Sci-Fi"),
    FANTASY("Fantasy"),
    ANIMATION("Animation"),
    ACTION("Action"),
    THRILLER("Thriller"),
    DRAMA("Drama"),
    DOCUMENTARY("Documentary"),
    COMEDY("Comedy"),
    SHORTS("Shorts"),
}

@Immutable
data class Movie(
    val id: String,
    val title: String,
    val tagline: String,
    val synopsis: String,
    val year: Int,
    val durationMs: Long,
    val rating: Double,
    val maturityRating: String,
    val resolutionBadge: String,
    val audioBadge: String,
    val genres: List<Genre>,
    val director: String,
    val studio: String,
    val cast: List<String>,
    val license: String,
    val videoUrl: String,
    val fallbackUrls: List<String> = emptyList(),
    @DrawableRes val posterRes: Int? = null,
    @DrawableRes val backdropRes: Int? = null,
    val artworkUrl: String? = null,
    val gradientStart: Color = Color(0xFF1F2436),
    val gradientEnd: Color = Color(0xFF0D0F16),
    val isSpotlight: Boolean = false,
    val isOpenCinemaOriginal: Boolean = false,
) {
    val allStreamUrls: List<String>
        get() = listOf(videoUrl) + fallbackUrls.filter { it.isNotBlank() && it != videoUrl }
    val formattedRuntime: String
        get() {
            val totalSeconds = durationMs / 1000L
            val minutes = totalSeconds / 60L
            val seconds = totalSeconds % 60L
            return when {
                minutes >= 60L -> "${minutes / 60L}h ${minutes % 60L}m"
                minutes > 0L && seconds > 0L -> "${minutes}m ${seconds}s"
                minutes > 0L -> "${minutes}m"
                else -> "${seconds}s"
            }
        }

    val primaryGenre: String
        get() = genres.firstOrNull()?.label ?: "Film"
}

@Immutable
data class WatchProgress(
    val movieId: String,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAtMs: Long,
) {
    val fraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val isCompleted: Boolean
        get() = fraction >= 0.92f
}
