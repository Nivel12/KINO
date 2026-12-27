package com.example.util

import java.net.URI
import java.util.Locale

data class ValidationOutcome(
    val valid: Boolean,
    val errorMessage: String? = null,
)

/**
 * Pure-Kotlin input, URL, upload-extension, and sliding-window rate-limit checks
 * aligned with firestore.rules constraints.
 */
object SecurityValidator {
    val ALLOWED_MATURITY_RATINGS = setOf("G", "PG", "PG-13", "16+", "18+")
    private val ALLOWED_VIDEO_EXTENSIONS = setOf(".mp4", ".m3u8", ".mpd")
    private val ALLOWED_IMAGE_EXTENSIONS = setOf(".jpg", ".jpeg", ".png", ".webp")
    private val SLUG_REGEX = Regex("^[a-zA-Z0-9_\\-]{2,80}$")

    fun slugifyId(raw: String): String {
        val cleaned = raw.trim().lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(64)
        return if (cleaned.length >= 2) cleaned else "item_${System.currentTimeMillis()}"
    }

    fun isValidId(id: String): Boolean = SLUG_REGEX.matches(id)

    fun validateHttpsUrl(rawUrl: String, requiredExtensions: Set<String>? = null): ValidationOutcome {
        val trimmed = rawUrl.trim()
        if (trimmed.isEmpty()) return ValidationOutcome(false, "URL is required")
        if (trimmed.length > 600) return ValidationOutcome(false, "URL must be 600 characters or fewer")
        if (trimmed.any { it.isWhitespace() }) return ValidationOutcome(false, "URL cannot contain spaces")

        val uri = runCatching { URI(trimmed) }.getOrNull()
            ?: return ValidationOutcome(false, "Invalid URL syntax")

        val scheme = uri.scheme?.lowercase(Locale.US)
        if (scheme != "https") {
            return ValidationOutcome(false, "Only secure https:// URLs are allowed")
        }

        val host = uri.host?.lowercase(Locale.US)?.trim().orEmpty()
        if (host.isEmpty()) return ValidationOutcome(false, "URL must include a valid host")
        if (isPrivateOrLoopbackHost(host)) {
            return ValidationOutcome(false, "Local, loopback, and private network hosts are blocked")
        }

        if (requiredExtensions != null) {
            val pathLower = uri.path?.lowercase(Locale.US).orEmpty()
            if (requiredExtensions.none { pathLower.endsWith(it) }) {
                return ValidationOutcome(
                    false,
                    "Allowed formats: ${requiredExtensions.joinToString(", ")}",
                )
            }
        }
        return ValidationOutcome(true)
    }

    fun validateVideoUpload(
        title: String,
        director: String,
        synopsis: String,
        streamUrl: String,
        downloadUrl: String,
        posterUrl: String,
        year: Int,
        durationMinutes: Int,
        maturityRating: String,
        genres: List<String>,
    ): ValidationOutcome {
        if (title.trim().length !in 2..120) return ValidationOutcome(false, "Title must be 2–120 characters")
        if (director.trim().length !in 2..100) return ValidationOutcome(false, "Director must be 2–100 characters")
        if (synopsis.trim().length !in 10..2000) return ValidationOutcome(false, "Synopsis must be 10–2000 characters")
        if (year !in 1900..2100) return ValidationOutcome(false, "Year must be between 1900 and 2100")
        if (durationMinutes !in 1..600) return ValidationOutcome(false, "Duration must be 1–600 minutes")
        if (maturityRating !in ALLOWED_MATURITY_RATINGS) return ValidationOutcome(false, "Select a valid maturity rating")
        if (genres.isEmpty() || genres.size > 6) return ValidationOutcome(false, "Select 1 to 6 genres")

        val streamCheck = validateHttpsUrl(streamUrl, ALLOWED_VIDEO_EXTENSIONS)
        if (!streamCheck.valid) return ValidationOutcome(false, "Stream URL: ${streamCheck.errorMessage}")

        if (downloadUrl.isNotBlank()) {
            val dlCheck = validateHttpsUrl(downloadUrl, setOf(".mp4"))
            if (!dlCheck.valid) return ValidationOutcome(false, "Download URL: ${dlCheck.errorMessage}")
        }
        if (posterUrl.isNotBlank()) {
            val posterCheck = validateHttpsUrl(posterUrl, ALLOWED_IMAGE_EXTENSIONS)
            if (!posterCheck.valid) return ValidationOutcome(false, "Poster URL: ${posterCheck.errorMessage}")
        }
        return ValidationOutcome(true)
    }

    fun validateNovelUpload(
        title: String,
        author: String,
        synopsis: String,
        coverUrl: String,
        year: Int,
        genres: List<String>,
    ): ValidationOutcome {
        if (title.trim().length !in 2..120) return ValidationOutcome(false, "Title must be 2–120 characters")
        if (author.trim().length !in 2..100) return ValidationOutcome(false, "Author must be 2–100 characters")
        if (synopsis.trim().length !in 10..2000) return ValidationOutcome(false, "Synopsis must be 10–2000 characters")
        if (year !in 1900..2100) return ValidationOutcome(false, "Year must be between 1900 and 2100")
        if (genres.isEmpty() || genres.size > 6) return ValidationOutcome(false, "Select 1 to 6 genres")
        if (coverUrl.isNotBlank()) {
            val coverCheck = validateHttpsUrl(coverUrl, ALLOWED_IMAGE_EXTENSIONS)
            if (!coverCheck.valid) return ValidationOutcome(false, "Cover URL: ${coverCheck.errorMessage}")
        }
        return ValidationOutcome(true)
    }

    fun validateChapterUpload(
        number: Int,
        title: String,
        body: String,
        estimatedMinutes: Int,
    ): ValidationOutcome {
        if (number !in 1..500) return ValidationOutcome(false, "Chapter number must be 1–500")
        if (title.trim().length !in 2..140) return ValidationOutcome(false, "Chapter title must be 2–140 characters")
        if (body.trim().length !in 20..60_000) return ValidationOutcome(false, "Chapter text must be 20–60,000 characters")
        if (estimatedMinutes !in 1..180) return ValidationOutcome(false, "Reading time must be 1–180 minutes")
        return ValidationOutcome(true)
    }

    private fun isPrivateOrLoopbackHost(host: String): Boolean {
        if (host == "localhost" || host.endsWith(".local") || host == "::1" || host == "[::1]") return true
        if (host == "169.254.169.254") return true
        val ipv4 = host.split(".")
        if (ipv4.size == 4 && ipv4.all { part -> part.toIntOrNull() in 0..255 }) {
            val a = ipv4[0].toInt()
            val b = ipv4[1].toInt()
            return a == 127 || a == 10 || a == 0 ||
                (a == 192 && b == 168) ||
                (a == 172 && b in 16..31) ||
                (a == 169 && b == 254)
        }
        return false
    }
}

/**
 * In-memory sliding-window rate limiter to protect admin mutations and analytics telemetry.
 * Server-side rate limiting should also be enforced on CDN/Cloud Functions in production.
 */
class ClientRateLimiter(
    private val maxRequests: Int,
    private val windowMs: Long,
) {
    private val timestamps = ArrayDeque<Long>()

    @Synchronized
    fun allow(nowMs: Long = System.currentTimeMillis()): Boolean {
        val cutoff = nowMs - windowMs
        while (timestamps.isNotEmpty() && timestamps.first() <= cutoff) {
            timestamps.removeFirst()
        }
        if (timestamps.size >= maxRequests) return false
        timestamps.addLast(nowMs)
        return true
    }

    @Synchronized
    fun retryAfterSeconds(nowMs: Long = System.currentTimeMillis()): Int {
        val oldest = timestamps.firstOrNull() ?: return 0
        val remaining = (oldest + windowMs - nowMs).coerceAtLeast(0L)
        return ((remaining + 999L) / 1000L).toInt()
    }
}
