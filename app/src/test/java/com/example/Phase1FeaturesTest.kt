package com.example

import com.example.data.model.Genre
import com.example.data.model.MovieCatalog
import com.example.ui.state.KinoViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase1FeaturesTest {

    @Test
    fun catalogHasTrendingAndNewReleases() {
        val trending = MovieCatalog.films.filter { it.isTrending }
        val newReleases = MovieCatalog.films.filter { it.isNewRelease }
        assertTrue("Expected trending films in catalog", trending.isNotEmpty())
        assertTrue("Expected new releases in catalog", newReleases.isNotEmpty())
    }

    @Test
    fun skipIntroWindowRespectsBounds() {
        val filmWithIntro = MovieCatalog.films.first { it.introEndMs > it.introStartMs }
        assertFalse(filmWithIntro.isInIntroWindow(filmWithIntro.introStartMs - 1L))
        assertTrue(filmWithIntro.isInIntroWindow(filmWithIntro.introStartMs))
        assertTrue(filmWithIntro.isInIntroWindow((filmWithIntro.introStartMs + filmWithIntro.introEndMs) / 2L))
        assertFalse(filmWithIntro.isInIntroWindow(filmWithIntro.introEndMs))
    }

    @Test
    fun searchSuggestionsMatchTitlesGenresAndDirectors() {
        val blank = KinoViewModel.buildSearchSuggestions(MovieCatalog.films, "   ")
        assertTrue(blank.isEmpty())

        val titleMatches = KinoViewModel.buildSearchSuggestions(MovieCatalog.films, "sintel")
        assertTrue(titleMatches.any { it.movieId == "sintel" })

        val genreMatches = KinoViewModel.buildSearchSuggestions(MovieCatalog.films, "sci-fi")
        assertTrue(genreMatches.any { it.genre == Genre.SCI_FI })

        val limited = KinoViewModel.buildSearchSuggestions(MovieCatalog.films, "e", limit = 3)
        assertEquals(3, limited.size)
        assertEquals(limited.size, limited.distinctBy { "${it.label}|${it.subtitle}" }.size)
    }

    @Test
    fun introWindowDisabledWhenEndNotAfterStart() {
        val film = MovieCatalog.films.first().copy(introStartMs = 0L, introEndMs = 0L)
        assertFalse(film.isInIntroWindow(0L))
        assertFalse(film.isInIntroWindow(5_000L))
    }
}
