package com.example

import com.example.data.model.MovieCatalog
import com.example.data.model.MovieReaction
import com.example.data.model.RecommendationEngine
import com.example.ui.screens.ModerationStatus
import com.example.ui.screens.WatchPartyModeration
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase3EngagementTest {

    @Test
    fun offlineDownload_onlyAllowedForExplicitlyFlaggedDirectMp4Titles() {
        val catalog = MovieCatalog.films
        val downloadable = catalog.filter { it.allowOfflineDownload }
        val streamingOnly = catalog.filter { !it.allowOfflineDownload }

        assertTrue("Expected at least one downloadable title", downloadable.isNotEmpty())
        assertTrue("Expected at least one streaming-only title", streamingOnly.isNotEmpty())

        downloadable.forEach { movie ->
            val url = movie.downloadableUrl()
            assertNotNull("Expected downloadable URL for ${movie.id}", url)
            assertTrue("Download URL should be MP4 for ${movie.id}", url!!.contains(".mp4", ignoreCase = true))
        }

        streamingOnly.forEach { movie ->
            assertNull("Streaming-only title ${movie.id} must not expose download URL", movie.downloadableUrl())
        }
    }

    @Test
    fun catalog_hasPopularThisWeekSelection() {
        val popular = MovieCatalog.films.filter { it.isPopularThisWeek }
        assertTrue("Expected multiple popular-this-week films", popular.size >= 3)
    }

    @Test
    fun recommendationEngine_respectsThumbsUpAndThumbsDown() {
        val catalog = MovieCatalog.films
        val disliked = catalog.first()
        val liked = catalog.first { it.id != disliked.id }

        val recommendations = RecommendationEngine.recommend(
            catalog = catalog,
            preferredGenres = emptySet(),
            progressList = emptyList(),
            watchlistIds = emptySet(),
            limit = 6,
            reactionsByMovieId = mapOf(
                disliked.id to MovieReaction.DISLIKE,
                liked.id to MovieReaction.LIKE,
            ),
        )

        assertFalse(
            "Disliked film should be excluded from recommendations",
            recommendations.any { it.movie.id == disliked.id },
        )
        assertTrue("Recommendations should remain non-empty", recommendations.isNotEmpty())
    }

    @Test
    fun watchPartyModeration_validatesLengthSpamAndCooldown() {
        val empty = WatchPartyModeration.validateMessage("   ", lastSentAtMs = 0L, nowMs = 5_000L)
        assertEquals(ModerationStatus.EMPTY, empty.status)

        val valid = WatchPartyModeration.validateMessage("  Ready to press play!  ", lastSentAtMs = 0L, nowMs = 5_000L)
        assertEquals(ModerationStatus.ALLOWED, valid.status)
        assertEquals("Ready to press play!", valid.sanitizedMessage)

        val cooldown = WatchPartyModeration.validateMessage("Hi again", lastSentAtMs = 5_000L, nowMs = 5_500L)
        assertEquals(ModerationStatus.COOLDOWN, cooldown.status)

        val spam = WatchPartyModeration.validateMessage("Free crypto giveaway now", lastSentAtMs = 0L, nowMs = 10_000L)
        assertEquals(ModerationStatus.BLOCKED_CONTENT, spam.status)

        val multiLink = WatchPartyModeration.validateMessage("https://a.test https://b.test", lastSentAtMs = 0L, nowMs = 10_000L)
        assertEquals(ModerationStatus.BLOCKED_CONTENT, multiLink.status)

        val tooLong = WatchPartyModeration.validateMessage("a".repeat(250), lastSentAtMs = 0L, nowMs = 10_000L)
        assertEquals(ModerationStatus.TOO_LONG, tooLong.status)
    }

    @Test
    fun watchPartyModeration_parsesRoomLinksAndCodes() {
        assertEquals("ABC123", WatchPartyModeration.parseRoomCodeInput("abc123"))
        assertEquals("ZX94KM", WatchPartyModeration.parseRoomCodeInput("kino://party/zx94km?movie=sintel"))
        assertNull(WatchPartyModeration.parseRoomCodeInput("ab"))
        assertNull(WatchPartyModeration.parseRoomCodeInput("   "))

        val code = WatchPartyModeration.generateRoomCode()
        assertEquals(6, code.length)
        assertTrue(code.all { it.isLetterOrDigit() })
    }
}
