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
    val isTrending: Boolean = false,
    val isNewRelease: Boolean = false,
    val introStartMs: Long = 0L,
    val introEndMs: Long = 0L,
    val allowOfflineDownload: Boolean = false,
    val downloadUrl: String? = null,
    val estimatedSizeMb: Int = 0,
    val isPopularThisWeek: Boolean = false,
) {
    val allStreamUrls: List<String>
        get() = listOf(videoUrl) + fallbackUrls.filter { it.isNotBlank() && it != videoUrl }

    fun isInIntroWindow(positionMs: Long): Boolean =
        introEndMs > introStartMs && positionMs in introStartMs until introEndMs

    fun downloadableUrl(): String? = allDownloadableUrls().firstOrNull()

    fun allDownloadableUrls(): List<String> {
        if (!allowOfflineDownload) return emptyList()
        val ordered = mutableListOf<String>()
        downloadUrl?.takeIf { it.isNotBlank() && it.contains(".mp4", ignoreCase = true) }?.let {
            ordered.add(it)
        }
        allStreamUrls.filter { it.contains(".mp4", ignoreCase = true) }.forEach { url ->
            if (url !in ordered) ordered.add(url)
        }
        return ordered
    }

    fun suggestedFileName(): String {
        val slug = title.lowercase()
            .replace(Regex("""[^a-z0-9]+"""), "_")
            .trim('_')
            .take(48)
            .ifBlank { id }
        return "$slug.mp4"
    }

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

enum class MovieReaction(val code: Int) {
    NONE(0),
    LIKE(1),
    DISLIKE(-1);

    companion object {
        fun fromCode(code: Int): MovieReaction = entries.firstOrNull { it.code == code } ?: NONE
    }
}

enum class AppLanguage(val tag: String, val label: String) {
    SYSTEM("", "System"),
    ENGLISH("en", "English"),
    KISWAHILI("sw", "Kiswahili"),
}

@Immutable
data class TitleRequest(
    val id: String,
    val title: String,
    val mediaType: String, // "Movie" or "Novel"
    val note: String,
    val createdAtMs: Long,
)

@Immutable
data class DownloadedVideoInfo(
    val movieId: String,
    val filePath: String,
    val sizeBytes: Long,
    val downloadedAtMs: Long,
)

@Immutable
data class VideoDownloadProgress(
    val movieId: String,
    val percent: Int, // 0..100
    val isDownloading: Boolean,
    val error: String? = null,
)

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

