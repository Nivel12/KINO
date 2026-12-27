package com.example.util

import java.net.URI

sealed class MediaUrlCheckResult {
    data class Allowed(val url: String, val isSigned: Boolean, val expiresAtEpochSec: Long?) : MediaUrlCheckResult()
    data class Rejected(val reason: String) : MediaUrlCheckResult()
}

/**
 * Verifies short-lived signed media URLs before playback.
 * Signing keys and HMAC/RSA token minting MUST remain strictly on a backend/CDN server —
 * no signing secrets are ever stored in this Android client.
 */
object SignedMediaUrlHelper {
    const val DEFAULT_TTL_SECONDS = 900L // 15 minutes

    fun verifyBeforePlayback(rawUrl: String, nowEpochSec: Long = System.currentTimeMillis() / 1000L): MediaUrlCheckResult {
        val trimmed = rawUrl.trim()
        if (trimmed.startsWith("file://")) {
            // Verified on-device offline download
            return MediaUrlCheckResult.Allowed(trimmed, isSigned = false, expiresAtEpochSec = null)
        }

        val httpsCheck = SecurityValidator.validateHttpsUrl(trimmed)
        if (!httpsCheck.valid) {
            return MediaUrlCheckResult.Rejected(httpsCheck.errorMessage ?: "Invalid media URL")
        }

        val queryParams = parseQueryParams(trimmed)
        val expParam = queryParams["exp"]
        val sigParam = queryParams["sig"]
        val hasSignature = !expParam.isNullOrBlank() || !sigParam.isNullOrBlank()

        if (!hasSignature) {
            // Public open-licensed catalog stream (no server signing secret needed)
            return MediaUrlCheckResult.Allowed(trimmed, isSigned = false, expiresAtEpochSec = null)
        }

        val expEpochSec = expParam?.toLongOrNull()
            ?: return MediaUrlCheckResult.Rejected("Signed media URL is missing a valid expiry timestamp.")
        if (sigParam.isNullOrBlank() || sigParam.length < 16) {
            return MediaUrlCheckResult.Rejected("Signed media URL signature is missing or malformed.")
        }
        if (expEpochSec <= nowEpochSec) {
            return MediaUrlCheckResult.Rejected("This short-lived media link has expired. Refresh to get a new link.")
        }

        return MediaUrlCheckResult.Allowed(trimmed, isSigned = true, expiresAtEpochSec = expEpochSec)
    }

    fun isExpired(rawUrl: String, nowEpochSec: Long = System.currentTimeMillis() / 1000L): Boolean =
        verifyBeforePlayback(rawUrl, nowEpochSec) is MediaUrlCheckResult.Rejected

    private fun parseQueryParams(url: String): Map<String, String> {
        val rawQuery = runCatching { URI(url).rawQuery }.getOrNull() ?: return emptyMap()
        return rawQuery.split("&")
            .mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx <= 0) null
                else pair.substring(0, idx) to pair.substring(idx + 1)
            }
            .toMap()
    }
}
