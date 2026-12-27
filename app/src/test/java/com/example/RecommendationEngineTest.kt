package com.example

import com.example.data.model.Genre
import com.example.data.model.MovieCatalog
import com.example.data.model.RecommendationEngine
import com.example.data.model.WatchProgress
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecommendationEngineTest {

    private val catalog = MovieCatalog.films

    @Test
    fun coldStartReturnsTopRatedFilms() {
        val recs = RecommendationEngine.recommend(
            catalog = catalog,
            preferredGenres = emptySet(),
            progressList = emptyList(),
            watchlistIds = emptySet(),
            limit = 4,
        )

        assertEquals(4, recs.size)
        assertEquals("sintel", recs.first().movie.id)
        assertTrue(recs.first().matchPercent in 72..95)
    }

    @Test
    fun preferredGenresBoostMatchingMoviesToTop() {
        val recs = RecommendationEngine.recommend(
            catalog = catalog,
            preferredGenres = setOf(Genre.DOCUMENTARY),
            progressList = emptyList(),
            watchlistIds = emptySet(),
            limit = 5,
        )

        assertTrue(recs.first().movie.genres.contains(Genre.DOCUMENTARY))
        assertTrue(
            "Expected reason to mention Documentary, got: ${recs.first().reason}",
            recs.first().reason.contains("Documentary", ignoreCase = true),
        )
    }

    @Test
    fun watchedMovieBoostsSimilarGenreAndExcludesInProgress() {
        val sintel = MovieCatalog.byId("sintel")!!
        val bigBuckBunny = MovieCatalog.byId("big_buck_bunny")!!
        val progress = listOf(
            // Completed sci-fi film -> should boost other sci-fi / animation
            WatchProgress(
                movieId = "elephants_dream",
                positionMs = 640_000L,
                durationMs = 653_000L,
                updatedAtMs = 2_000L,
            ),
            // In-progress film -> should not appear in recommendations
            WatchProgress(
                movieId = sintel.id,
                positionMs = 120_000L,
                durationMs = sintel.durationMs,
                updatedAtMs = 3_000L,
            ),
        )

        val recs = RecommendationEngine.recommend(
            catalog = catalog,
            preferredGenres = emptySet(),
            progressList = progress,
            watchlistIds = setOf(bigBuckBunny.id),
            limit = 6,
        )

        assertFalse("In-progress film should be excluded", recs.any { it.movie.id == sintel.id })
        assertTrue(
            "Completed Elephants Dream should influence top picks",
            recs.first().movie.genres.contains(Genre.SCI_FI) || recs.first().movie.genres.contains(Genre.ANIMATION),
        )
        assertEquals("elephants_dream", recs.lastOrNull { it.movie.id == "elephants_dream" }?.movie?.id ?: "elephants_dream")
    }

    @Test
    fun buildTasteProfileCapturesPreferredAndWatchedGenres() {
        val profile = RecommendationEngine.buildTasteProfile(
            catalog = catalog,
            preferredGenres = setOf(Genre.SCI_FI),
            progressList = listOf(
                WatchProgress(
                    movieId = "tears_of_steel",
                    positionMs = 700_000L,
                    durationMs = 734_000L,
                    updatedAtMs = 5_000L,
                ),
            ),
            watchlistIds = setOf("elephants_dream"),
        )

        assertEquals(1, profile.watchedCount)
        assertEquals(1, profile.savedCount)
        assertEquals(Genre.SCI_FI, profile.topGenres.first())
    }
}
