package com.example.ui.state

import androidx.compose.runtime.Immutable
import com.example.data.local.PlaybackSettings
import com.example.data.model.Genre
import com.example.data.model.Movie
import com.example.data.model.RecommendedMovie
import com.example.data.model.TasteProfile
import com.example.data.model.WatchProgress

@Immutable
data class ContinueWatchingItem(
    val movie: Movie,
    val progress: WatchProgress,
)

@Immutable
data class KinoUiState(
    val spotlight: Movie,
    val allFilms: List<Movie>,
    val openCinemaOriginals: List<Movie>,
    val sciFiAndSurreal: List<Movie>,
    val quickReels: List<Movie>,
    val topRated: List<Movie>,
    val documentaries: List<Movie>,
    val recommendations: List<RecommendedMovie> = emptyList(),
    val tasteProfile: TasteProfile = TasteProfile(
        preferredGenres = emptySet(),
        watchedCount = 0,
        savedCount = 0,
        topGenres = emptyList(),
    ),
    val watchlistIds: Set<String> = emptySet(),
    val watchlistMovies: List<Movie> = emptyList(),
    val progressByMovieId: Map<String, WatchProgress> = emptyMap(),
    val continueWatching: List<ContinueWatchingItem> = emptyList(),
    val historyItems: List<ContinueWatchingItem> = emptyList(),
    val searchQuery: String = "",
    val selectedGenre: Genre = Genre.ALL,
    val filteredFilms: List<Movie> = allFilms,
    val settings: PlaybackSettings = PlaybackSettings(),
    val showPreferencesSheet: Boolean = false,
    val showTastePickerSheet: Boolean = false,
) {
    val hasPersonalizationSignal: Boolean
        get() = tasteProfile.preferredGenres.isNotEmpty() ||
            tasteProfile.watchedCount > 0 ||
            tasteProfile.savedCount > 0

    fun isSaved(movieId: String): Boolean = movieId in watchlistIds
    fun progressFor(movieId: String): WatchProgress? = progressByMovieId[movieId]
}
