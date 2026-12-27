package com.example

import com.example.data.local.LocalAnalyticsTracker
import com.example.util.ClientRateLimiter
import com.example.util.MediaUrlCheckResult
import com.example.util.SecurityValidator
import com.example.util.SignedMediaUrlHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase4SecurityTest {

    @Test
    fun validator_blocksHttpPrivateHostsAndInvalidExtensions() {
        assertFalse(SecurityValidator.validateHttpsUrl("http://example.com/v.mp4").valid)
        assertFalse(SecurityValidator.validateHttpsUrl("javascript:alert(1)").valid)
        assertFalse(SecurityValidator.validateHttpsUrl("https://127.0.0.1/v.mp4").valid)
        assertFalse(SecurityValidator.validateHttpsUrl("https://localhost/v.mp4").valid)
        assertFalse(SecurityValidator.validateHttpsUrl("https://169.254.169.254/latest").valid)
        assertFalse(SecurityValidator.validateHttpsUrl("https://192.168.1.5/v.mp4").valid)
        assertFalse(SecurityValidator.validateHttpsUrl("https://10.0.0.2/v.mp4").valid)
        assertFalse(SecurityValidator.validateHttpsUrl("https://cdn.example.com/doc.pdf", setOf(".mp4", ".m3u8")).valid)

        assertTrue(SecurityValidator.validateHttpsUrl("https://cdn.example.com/stream.m3u8", setOf(".mp4", ".m3u8", ".mpd")).valid)
        assertTrue(SecurityValidator.validateHttpsUrl("https://cdn.example.com/film.mp4", setOf(".mp4")).valid)
    }

    @Test
    fun validator_checksVideoNovelAndChapterBounds() {
        val okVideo = SecurityValidator.validateVideoUpload(
            title = "Savannah Sky",
            director = "Amina Ochieng",
            synopsis = "A vibrant short film filmed across the Rift Valley at sunrise.",
            streamUrl = "https://cdn.example.com/savannah.m3u8",
            downloadUrl = "https://cdn.example.com/savannah.mp4",
            posterUrl = "",
            year = 2026,
            durationMinutes = 14,
            maturityRating = "PG",
            genres = listOf("Drama"),
        )
        assertTrue(okVideo.valid)

        val badVideo = SecurityValidator.validateVideoUpload(
            title = "A",
            director = "Amina",
            synopsis = "Too short",
            streamUrl = "http://insecure.example.com/a.mp4",
            downloadUrl = "",
            posterUrl = "",
            year = 2026,
            durationMinutes = 0,
            maturityRating = "INVALID",
            genres = emptyList(),
        )
        assertFalse(badVideo.valid)

        assertFalse(SecurityValidator.validateChapterUpload(0, "Title", "Too short", 5).valid)
        assertTrue(SecurityValidator.validateChapterUpload(1, "Opening Dawn", "This chapter contains enough text to pass minimum validation checks.", 4).valid)
    }

    @Test
    fun signedMediaUrlHelper_verifiesExpiryAndLocalFiles() {
        val now = 1_800_000_000L
        val local = SignedMediaUrlHelper.verifyBeforePlayback("file:///data/user/0/app/files/sintel.mp4", now)
        assertTrue(local is MediaUrlCheckResult.Allowed)

        val publicOpen = SignedMediaUrlHelper.verifyBeforePlayback("https://cdn.example.com/sintel.mp4", now)
        assertTrue(publicOpen is MediaUrlCheckResult.Allowed && !publicOpen.isSigned)

        val validSigned = SignedMediaUrlHelper.verifyBeforePlayback(
            "https://cdn.example.com/sintel.m3u8?exp=${now + 300}&sig=abcdef0123456789abcdef",
            now,
        )
        assertTrue(validSigned is MediaUrlCheckResult.Allowed && validSigned.isSigned)

        val expiredSigned = SignedMediaUrlHelper.verifyBeforePlayback(
            "https://cdn.example.com/sintel.m3u8?exp=${now - 10}&sig=abcdef0123456789abcdef",
            now,
        )
        assertTrue(expiredSigned is MediaUrlCheckResult.Rejected)

        val badSig = SignedMediaUrlHelper.verifyBeforePlayback(
            "https://cdn.example.com/sintel.m3u8?exp=${now + 300}&sig=short",
            now,
        )
        assertTrue(badSig is MediaUrlCheckResult.Rejected)
    }

    @Test
    fun clientRateLimiter_enforcesSlidingWindow() {
        val limiter = ClientRateLimiter(maxRequests = 2, windowMs = 1_000L)
        assertTrue(limiter.allow(nowMs = 100L))
        assertTrue(limiter.allow(nowMs = 200L))
        assertFalse(limiter.allow(nowMs = 500L))
        assertTrue(limiter.allow(nowMs = 1_200L))
    }

    @Test
    fun localAnalyticsTracker_aggregatesViewsBuffersAndErrors() {
        LocalAnalyticsTracker.clear()
        LocalAnalyticsTracker.recordView("sintel", "Sintel")
        LocalAnalyticsTracker.recordView("sintel", "Sintel")
        LocalAnalyticsTracker.recordBuffer("sintel", "Sintel", 1_500L)
        LocalAnalyticsTracker.recordError("sintel", "Sintel")

        val summary = LocalAnalyticsTracker.sessionSummaries.value["sintel"]!!
        assertEquals(2, summary.views)
        assertEquals(1, summary.bufferCount)
        assertEquals(1_500L, summary.totalBufferMs)
        assertEquals(1, summary.errorCount)
        LocalAnalyticsTracker.clear()
    }
}
