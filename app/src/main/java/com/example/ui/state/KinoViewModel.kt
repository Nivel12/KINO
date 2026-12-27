package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.KinoDatabase
import com.example.data.local.PlaybackPreferences
import com.example.data.local.PlaybackSettings
import com.example.data.model.Genre
import com.example.data.model.Movie
import com.example.data.model.RecommendationEngine
import com.example.data.model.WatchProgress
import com.example.data.repository.KinoRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class KinoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: KinoRepository

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedGenreFlow = MutableStateFlow(Genre.ALL)
    private val preferencesSheetFlow = MutableStateFlow(false)
    private val tastePickerSheetFlow = MutableStateFlow(false)

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<KinoUiState>

    init {
        val database = KinoDatabase.getInstance(application)
        val preferences = PlaybackPreferences(application)
        repository = KinoRepository(database.kinoDao(), preferences)

        val catalog = repository.catalog
        val originals = catalog.filter { it.isOpenCinemaOriginal }
        val sciFi = catalog.filter { Genre.SCI_FI in it.genres || Genre.THRILLER in it.genres || Genre.FANTASY in it.genres }
        val quickReels = catalog.filter { Genre.SHORTS in it.genres || it.durationMs <= 120_000L }
        val topRated = catalog.sortedByDescending { it.rating }
        val documentaries = catalog.filter { Genre.DOCUMENTARY in it.genres }

        val initialRecommendations = RecommendationEngine.recommend(
            catalog = catalog,
            preferredGenres = emptySet(),
            progressList = emptyList(),
            watchlistIds = emptySet(),
        )

        uiState = combine(
            repository.watchlistIdOrder,
            repository.watchProgressList,
            repository.playbackSettings,
            searchQueryFlow,
            selectedGenreFlow,
            preferencesSheetFlow,
            tastePickerSheetFlow,
        ) { values ->
            @Suppress("UNCHECKED_CAST")
            val watchlistOrder = values[0] as List<String>
            @Suppress("UNCHECKED_CAST")
            val progressList = values[1] as List<WatchProgress>
            val settings = values[2] as PlaybackSettings
            val query = values[3] as String
            val genre = values[4] as Genre
            val showPrefs = values[5] as Boolean
            val showTastePicker = values[6] as Boolean

            val watchlistSet = watchlistOrder.toSet()
            val watchlistMovies = watchlistOrder.mapNotNull { repository.findMovie(it) }
            val progressMap = progressList.associateBy { it.movieId }
            val historyItems = progressList.mapNotNull { progress ->
                repository.findMovie(progress.movieId)?.let { movie ->
                    ContinueWatchingItem(movie = movie, progress = progress)
                }
            }
            val continueWatching = historyItems.filter { !it.progress.isCompleted && it.progress.positionMs > 1_000L }

            val recommendations = RecommendationEngine.recommend(
                catalog = catalog,
                preferredGenres = settings.preferredGenres,
                progressList = progressList,
                watchlistIds = watchlistSet,
                limit = 6,
            )
            val tasteProfile = RecommendationEngine.buildTasteProfile(
                catalog = catalog,
                preferredGenres = settings.preferredGenres,
                progressList = progressList,
                watchlistIds = watchlistSet,
            )

            val normalizedQuery = query.trim().lowercase()
            val filtered = catalog.filter { movie ->
                val matchesGenre = genre == Genre.ALL || genre in movie.genres
                val matchesQuery = normalizedQuery.isEmpty() ||
                    movie.title.lowercase().contains(normalizedQuery) ||
                    movie.director.lowercase().contains(normalizedQuery) ||
                    movie.studio.lowercase().contains(normalizedQuery) ||
                    movie.synopsis.lowercase().contains(normalizedQuery) ||
                    movie.genres.any { it.label.lowercase().contains(normalizedQuery) }
                matchesGenre && matchesQuery
            }

            KinoUiState(
                spotlight = repository.spotlight,
                allFilms = catalog,
                openCinemaOriginals = originals,
                sciFiAndSurreal = sciFi,
                quickReels = quickReels,
                topRated = topRated,
                documentaries = documentaries,
                recommendations = recommendations,
                tasteProfile = tasteProfile,
                watchlistIds = watchlistSet,
                watchlistMovies = watchlistMovies,
                progressByMovieId = progressMap,
                continueWatching = continueWatching,
                historyItems = historyItems,
                searchQuery = query,
                selectedGenre = genre,
                filteredFilms = filtered,
                settings = settings,
                showPreferencesSheet = showPrefs,
                showTastePickerSheet = showTastePicker,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = KinoUiState(
                spotlight = repository.spotlight,
                allFilms = catalog,
                openCinemaOriginals = originals,
                sciFiAndSurreal = sciFi,
                quickReels = quickReels,
                topRated = topRated,
                documentaries = documentaries,
                recommendations = initialRecommendations,
                filteredFilms = catalog,
            ),
        )
    }

    fun movieById(movieId: String): Movie? = repository.findMovie(movieId)

    fun relatedMovies(movie: Movie): List<Movie> =
        repository.relatedMoviesForUser(movie, uiState.value.settings.preferredGenres)

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun selectGenre(genre: Genre) {
        selectedGenreFlow.value = genre
    }

    fun clearFilters() {
        searchQueryFlow.value = ""
        selectedGenreFlow.value = Genre.ALL
    }

    fun toggleWatchlist(movieId: String) {
        val currentlySaved = movieId in uiState.value.watchlistIds
        viewModelScope.launch {
            repository.toggleWatchlist(movieId, currentlySaved)
            _events.tryEmit(if (currentlySaved) "Removed from My List" else "Added to My List")
        }
    }

    fun savePlaybackProgress(movieId: String, positionMs: Long, durationMs: Long) {
        if (durationMs <= 0L) return
        viewModelScope.launch {
            repository.saveProgress(movieId, positionMs, durationMs)
        }
    }

    fun removeProgress(movieId: String) {
        viewModelScope.launch {
            repository.removeProgress(movieId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAllProgress()
            _events.tryEmit("Watch history cleared")
        }
    }

    fun setPreferencesSheetVisible(visible: Boolean) {
        preferencesSheetFlow.value = visible
    }

    fun setTastePickerVisible(visible: Boolean) {
        tastePickerSheetFlow.value = visible
    }

    fun togglePreferredGenre(genre: Genre) {
        viewModelScope.launch {
            repository.togglePreferredGenre(genre)
        }
    }

    fun savePreferredGenres(genres: Set<Genre>) {
        viewModelScope.launch {
            repository.setPreferredGenres(genres)
            tastePickerSheetFlow.value = false
            _events.tryEmit(
                if (genres.isEmpty()) "Recommendations reset to watch history"
                else "Updated your taste profile"
            )
        }
    }

    fun setAutoplayNext(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoplayNext(enabled) }
    }

    fun setPreferHighQuality(enabled: Boolean) {
        viewModelScope.launch { repository.setPreferHighQuality(enabled) }
    }

    fun setCaptionsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setCaptionsEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }
}
