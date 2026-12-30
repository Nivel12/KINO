package com.example.ui.state

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.KinoDatabase
import com.example.data.local.PlaybackPreferences
import com.example.data.local.PlaybackSettings
import com.example.data.model.AppLanguage
import com.example.data.model.DownloadedVideoInfo
import com.example.data.model.Genre
import com.example.data.model.Movie
import com.example.data.model.MovieReaction
import com.example.data.model.Novel
import com.example.data.model.NovelBookmark
import com.example.data.model.NovelGenre
import com.example.data.model.ReaderTheme
import com.example.data.model.ReadingProgress
import com.example.data.model.RecommendationEngine
import com.example.data.model.TitleRequest
import com.example.data.model.VideoDownloadProgress
import com.example.data.model.WatchProgress
import com.example.data.remote.FreeBookSource
import com.example.data.remote.FreeBookTopic
import com.example.data.remote.FreeEbookItem
import com.example.data.remote.FreeLibraryService
import com.example.data.remote.OpenLibraryService
import com.example.data.repository.KinoRepository
import com.example.util.NotificationHelper
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private data class NovelUserSnapshot(
    val progressList: List<ReadingProgress>,
    val bookmarks: List<NovelBookmark>,
    val offlineIds: Set<String>,
    val query: String,
    val genre: NovelGenre,
)

private data class MovieUserSnapshot(
    val watchlistOrder: List<String>,
    val progressList: List<WatchProgress>,
    val settings: PlaybackSettings,
    val query: String,
    val genre: Genre,
)

private data class EngagementSnapshot(
    val reactions: Map<String, MovieReaction>,
    val requests: List<TitleRequest>,
    val downloads: Map<String, DownloadedVideoInfo>,
    val activeDownloads: Map<String, VideoDownloadProgress>,
    val previewMovie: Movie?,
)

private data class SheetFlags(
    val showPreferences: Boolean,
    val showTastePicker: Boolean,
    val showRequestTitle: Boolean,
)

private data class FreeLibraryControls(
    val source: FreeBookSource = FreeBookSource.GUTENBERG,
    val topic: FreeBookTopic = FreeBookTopic.POPULAR,
    val items: List<FreeEbookItem> = FreeLibraryService.curatedClassics,
    val nextPageToken: String? = null,
    val downloadingIds: Set<String> = emptySet(),
    val isSearching: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isImportingLocal: Boolean = false,
    val notice: String? = null,
)

private data class FreeLibrarySnapshot(
    val cachedBooks: List<Novel>,
    val controls: FreeLibraryControls,
)

class KinoViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: KinoRepository
    private val downloadJobs = mutableMapOf<String, Job>()
    private var freeLibraryFetchJob: Job? = null

    private val searchQueryFlow = MutableStateFlow("")
    private val selectedGenreFlow = MutableStateFlow(Genre.ALL)
    private val novelSearchQueryFlow = MutableStateFlow("")
    private val selectedNovelGenreFlow = MutableStateFlow(NovelGenre.ALL)
    private val preferencesSheetFlow = MutableStateFlow(false)
    private val tastePickerSheetFlow = MutableStateFlow(false)
    private val requestSheetFlow = MutableStateFlow(false)
    private val previewMovieFlow = MutableStateFlow<Movie?>(null)
    private val freeLibraryControlsFlow = MutableStateFlow(FreeLibraryControls())

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 1)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<KinoUiState>

    init {
        val database = KinoDatabase.getInstance(application)
        val preferences = PlaybackPreferences(application)
        repository = KinoRepository(database.kinoDao(), preferences, application)

        val catalog = repository.catalog
        val novels = repository.novels
        val trendingNovels = novels.filter { it.isTrending }.ifEmpty { novels.take(4) }
        viewModelScope.launch { repository.loadCachedFreeBooks() }
        val trending = catalog.filter { it.isTrending }.ifEmpty { catalog.take(6) }
        val newReleases = catalog.filter { it.isNewRelease }.sortedByDescending { it.year }
            .ifEmpty { catalog.sortedByDescending { it.year }.take(6) }
        val popularThisWeek = catalog.filter { it.isPopularThisWeek }.sortedByDescending { it.rating }
            .ifEmpty { catalog.sortedByDescending { it.rating }.take(6) }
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

        val movieSnapshotFlow = combine(
            repository.watchlistIdOrder,
            repository.watchProgressList,
            repository.playbackSettings,
            searchQueryFlow,
            selectedGenreFlow,
        ) { watchlistOrder, progressList, settings, query, genre ->
            MovieUserSnapshot(watchlistOrder, progressList, settings, query, genre)
        }

        val novelSnapshotFlow = combine(
            repository.readingProgressList,
            repository.novelBookmarks,
            repository.offlineNovelIds,
            novelSearchQueryFlow,
            selectedNovelGenreFlow,
        ) { readingProgress, bookmarks, offlineIds, novelQuery, novelGenre ->
            NovelUserSnapshot(readingProgress, bookmarks, offlineIds, novelQuery, novelGenre)
        }

        val engagementSnapshotFlow = combine(
            repository.reactionsByMovieId,
            repository.titleRequests,
            repository.downloadedVideos,
            repository.activeDownloadProgress ?: flowOf(emptyMap()),
            previewMovieFlow,
        ) { reactions, requests, downloads, active, preview ->
            EngagementSnapshot(reactions, requests, downloads, active, preview)
        }

        val sheetFlagsFlow = combine(
            preferencesSheetFlow,
            tastePickerSheetFlow,
            requestSheetFlow,
        ) { prefs, taste, request ->
            SheetFlags(prefs, taste, request)
        }

        val freeLibraryFlow = combine(
            repository.cachedFreeBooks,
            freeLibraryControlsFlow,
        ) { cached, controls ->
            FreeLibrarySnapshot(cached, controls)
        }

        uiState = combine(
            movieSnapshotFlow,
            novelSnapshotFlow,
            engagementSnapshotFlow,
            sheetFlagsFlow,
            freeLibraryFlow,
        ) { movieData, novelData, engagement, sheets, freeLib ->
            val watchlistSet = movieData.watchlistOrder.toSet()
            val watchlistMovies = movieData.watchlistOrder.mapNotNull { repository.findMovie(it) }
            val progressMap = movieData.progressList.associateBy { it.movieId }
            val historyItems = movieData.progressList.mapNotNull { progress ->
                repository.findMovie(progress.movieId)?.let { movie ->
                    ContinueWatchingItem(movie = movie, progress = progress)
                }
            }
            val continueWatching = historyItems.filter { !it.progress.isCompleted && it.progress.positionMs > 1_000L }

            val recommendations = RecommendationEngine.recommend(
                catalog = catalog,
                preferredGenres = movieData.settings.preferredGenres,
                progressList = movieData.progressList,
                watchlistIds = watchlistSet,
                limit = 6,
                reactionsByMovieId = engagement.reactions,
            )
            val tasteProfile = RecommendationEngine.buildTasteProfile(
                catalog = catalog,
                preferredGenres = movieData.settings.preferredGenres,
                progressList = movieData.progressList,
                watchlistIds = watchlistSet,
            )

            // Boost popular this week slightly with local likes
            val dynamicPopular = popularThisWeek.sortedByDescending { movie ->
                movie.rating + if (engagement.reactions[movie.id] == MovieReaction.LIKE) 1.0 else 0.0
            }

            val normalizedQuery = movieData.query.trim().lowercase()
            val filtered = catalog.filter { movie ->
                val matchesGenre = movieData.genre == Genre.ALL || movieData.genre in movie.genres
                val matchesQuery = normalizedQuery.isEmpty() ||
                    movie.title.lowercase().contains(normalizedQuery) ||
                    movie.director.lowercase().contains(normalizedQuery) ||
                    movie.studio.lowercase().contains(normalizedQuery) ||
                    movie.synopsis.lowercase().contains(normalizedQuery) ||
                    movie.genres.any { it.label.lowercase().contains(normalizedQuery) }
                matchesGenre && matchesQuery
            }

            val suggestions = buildSearchSuggestions(catalog, movieData.query)

            val combinedNovels = freeLib.cachedBooks + novels
            val readingMap = novelData.progressList.associateBy { it.novelId }
            val continueReading = novelData.progressList.mapNotNull { progress ->
                repository.findNovel(progress.novelId)?.let { novel ->
                    ContinueReadingItem(novel = novel, progress = progress)
                }
            }
            val filteredNovels = filterNovels(combinedNovels, novelData.query, novelData.genre)
            val offlineNovels = combinedNovels.filter { it.id in novelData.offlineIds }

            KinoUiState(
                spotlight = repository.spotlight,
                allFilms = catalog,
                trendingFilms = trending,
                newReleases = newReleases,
                popularThisWeek = dynamicPopular,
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
                searchQuery = movieData.query,
                selectedGenre = movieData.genre,
                searchSuggestions = suggestions,
                filteredFilms = filtered,
                settings = movieData.settings,
                showPreferencesSheet = sheets.showPreferences,
                showTastePickerSheet = sheets.showTastePicker,
                allNovels = combinedNovels,
                trendingNovels = trendingNovels,
                offlineNovels = offlineNovels,
                offlineNovelIds = novelData.offlineIds,
                novelSearchQuery = novelData.query,
                selectedNovelGenre = novelData.genre,
                filteredNovels = filteredNovels,
                readingProgressByNovelId = readingMap,
                continueReading = continueReading,
                novelBookmarks = novelData.bookmarks,
                freeLibrarySource = freeLib.controls.source,
                freeLibraryTopic = freeLib.controls.topic,
                freeLibraryItems = freeLib.controls.items,
                freeLibraryNextPageToken = freeLib.controls.nextPageToken,
                downloadingFreeBookIds = freeLib.controls.downloadingIds,
                isSearchingFreeLibrary = freeLib.controls.isSearching,
                isLoadingMoreFreeLibrary = freeLib.controls.isLoadingMore,
                isImportingLocalBook = freeLib.controls.isImportingLocal,
                freeLibraryNotice = freeLib.controls.notice,
                reactionsByMovieId = engagement.reactions,
                titleRequests = engagement.requests,
                downloadedVideos = engagement.downloads,
                activeDownloads = engagement.activeDownloads,
                previewMovie = engagement.previewMovie,
                showRequestSheet = sheets.showRequestTitle,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = KinoUiState(
                spotlight = repository.spotlight,
                allFilms = catalog,
                trendingFilms = trending,
                newReleases = newReleases,
                popularThisWeek = popularThisWeek,
                openCinemaOriginals = originals,
                sciFiAndSurreal = sciFi,
                quickReels = quickReels,
                topRated = topRated,
                documentaries = documentaries,
                recommendations = initialRecommendations,
                filteredFilms = catalog,
                allNovels = novels,
                trendingNovels = trendingNovels,
                filteredNovels = novels,
                freeLibraryItems = FreeLibraryService.curatedClassics,
            ),
        )
    }

    fun movieById(movieId: String): Movie? = repository.findMovie(movieId)

    fun novelById(novelId: String): Novel? = repository.findNovel(novelId)

    fun selectFreeLibrarySource(source: FreeBookSource) {
        if (source == FreeBookSource.LOCAL) return
        val current = freeLibraryControlsFlow.value
        if (current.source == source) return
        freeLibraryFetchJob?.cancel()
        val defaults = when (source) {
            FreeBookSource.OPEN_LIBRARY -> OpenLibraryService.curatedOpenLibraryBooks
            else -> FreeLibraryService.curatedClassics
        }
        freeLibraryControlsFlow.update {
            it.copy(
                source = source,
                items = defaults,
                nextPageToken = null,
                isSearching = false,
                isLoadingMore = false,
                notice = null,
            )
        }
        val query = novelSearchQueryFlow.value
        if (query.isNotBlank() || current.topic != FreeBookTopic.POPULAR) {
            fetchFreeLibrary(source = source, query = query, topic = current.topic, pageToken = null, append = false)
        }
    }

    fun selectFreeLibraryTopic(topic: FreeBookTopic) {
        val current = freeLibraryControlsFlow.value
        if (current.topic == topic && current.nextPageToken != null) return
        freeLibraryControlsFlow.update { it.copy(topic = topic, notice = null, nextPageToken = null) }
        fetchFreeLibrary(
            source = current.source,
            query = novelSearchQueryFlow.value,
            topic = topic,
            pageToken = null,
            append = false,
        )
    }

    fun searchFreeLibrary(query: String) {
        val current = freeLibraryControlsFlow.value
        fetchFreeLibrary(
            source = current.source,
            query = query,
            topic = current.topic,
            pageToken = null,
            append = false,
        )
    }

    fun loadMoreFreeLibrary() {
        val current = freeLibraryControlsFlow.value
        val token = current.nextPageToken ?: return
        if (current.isLoadingMore || current.isSearching) return
        fetchFreeLibrary(
            source = current.source,
            query = novelSearchQueryFlow.value,
            topic = current.topic,
            pageToken = token,
            append = true,
        )
    }

    private fun fetchFreeLibrary(
        source: FreeBookSource,
        query: String,
        topic: FreeBookTopic,
        pageToken: String?,
        append: Boolean,
    ) {
        freeLibraryFetchJob?.cancel()
        freeLibraryFetchJob = viewModelScope.launch {
            freeLibraryControlsFlow.update {
                it.copy(
                    isSearching = !append,
                    isLoadingMore = append,
                    notice = null,
                )
            }
            val result = repository.browseFreeLibrary(
                source = source,
                query = query,
                topic = topic,
                pageToken = pageToken,
            )
            result.onSuccess { page ->
                freeLibraryControlsFlow.update { prev ->
                    if (append) {
                        val merged = (prev.items + page.items).distinctBy { it.novelId }
                        prev.copy(
                            items = merged,
                            nextPageToken = page.nextPageToken,
                            isSearching = false,
                            isLoadingMore = false,
                            notice = if (page.items.isEmpty()) "No additional books on this page." else null,
                        )
                    } else if (page.items.isEmpty()) {
                        prev.copy(
                            nextPageToken = null,
                            isSearching = false,
                            isLoadingMore = false,
                            notice = "No matching public-domain books found.",
                        )
                    } else {
                        prev.copy(
                            items = page.items,
                            nextPageToken = page.nextPageToken,
                            isSearching = false,
                            isLoadingMore = false,
                            notice = null,
                        )
                    }
                }
                if (page.items.isNotEmpty()) {
                    val label = source.label
                    _events.tryEmit(
                        if (append) "Loaded ${page.items.size} more from $label"
                        else "Found ${page.items.size} free $label books",
                    )
                }
            }.onFailure { err ->
                val msg = "Offline or unreachable — showing curated classics."
                freeLibraryControlsFlow.update {
                    it.copy(
                        isSearching = false,
                        isLoadingMore = false,
                        notice = msg,
                    )
                }
                _events.tryEmit(err.localizedMessage?.take(60) ?: msg)
            }
        }
    }

    fun openOrDownloadFreeBook(item: FreeEbookItem, onReady: (String) -> Unit) {
        val existing = repository.findNovel(item.novelId)
        if (existing != null) {
            onReady(existing.id)
            return
        }
        if (item.novelId in freeLibraryControlsFlow.value.downloadingIds) return
        viewModelScope.launch {
            freeLibraryControlsFlow.update { it.copy(downloadingIds = it.downloadingIds + item.novelId) }
            val result = repository.downloadFreeEbook(item)
            freeLibraryControlsFlow.update { it.copy(downloadingIds = it.downloadingIds - item.novelId) }
            result.onSuccess { novel ->
                _events.tryEmit("Saved \"${novel.title}\" (${novel.chapterCount} ch) offline")
                onReady(novel.id)
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Unable to download ebook")
            }
        }
    }

    fun importLocalEbook(uri: Uri, onReady: (String) -> Unit) {
        if (freeLibraryControlsFlow.value.isImportingLocal) return
        viewModelScope.launch {
            freeLibraryControlsFlow.update { it.copy(isImportingLocal = true, notice = null) }
            val result = repository.importLocalEbook(uri)
            freeLibraryControlsFlow.update { it.copy(isImportingLocal = false) }
            result.onSuccess { novel ->
                _events.tryEmit("Imported \"${novel.title}\" (${novel.chapterCount} ch)")
                onReady(novel.id)
            }.onFailure { err ->
                val msg = err.localizedMessage ?: "Unable to import text file"
                freeLibraryControlsFlow.update { it.copy(notice = msg) }
                _events.tryEmit(msg)
            }
        }
    }

    fun exportNovelToUri(novel: Novel, destinationUri: Uri) {
        viewModelScope.launch {
            val result = repository.exportNovelToUri(novel, destinationUri)
            result.onSuccess {
                _events.tryEmit("Saved \"${novel.suggestedFileName()}\" to your device")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Unable to export ebook")
            }
        }
    }

    fun exportMovieToUri(movie: Movie, destinationUri: Uri) {
        viewModelScope.launch {
            val result = repository.exportMovieToUri(movie, destinationUri)
            result.onSuccess {
                _events.tryEmit("Saved \"${movie.suggestedFileName()}\" to your device")
            }.onFailure { err ->
                _events.tryEmit(err.localizedMessage ?: "Unable to save video file")
            }
        }
    }

    fun localVideoPath(movieId: String): String? = repository.localVideoFile(movieId)?.absolutePath

    fun relatedMovies(movie: Movie): List<Movie> =
        repository.relatedMoviesForUser(movie, uiState.value.settings.preferredGenres)

    fun pickSurpriseMovie(): Movie {
        val current = uiState.value
        val candidatePool = current.allFilms.filter { movie ->
            current.reactionFor(movie.id) != MovieReaction.DISLIKE
        }.ifEmpty { current.allFilms }

        val preferredMatches = candidatePool.filter { movie ->
            movie.genres.any { it in current.settings.preferredGenres }
        }
        val pool = if (preferredMatches.size >= 2) preferredMatches else candidatePool
        val unseen = pool.filter { movie ->
            val p = current.progressFor(movie.id)
            p == null || !p.isCompleted
        }.ifEmpty { pool }

        return unseen.random()
    }

    fun showPreview(movie: Movie?) {
        previewMovieFlow.value = movie
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun submitSearchQuery(query: String) {
        searchQueryFlow.value = query
        if (query.trim().length >= 2) {
            viewModelScope.launch { repository.addRecentSearch(query) }
        }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch { repository.removeRecentSearch(query) }
    }

    fun clearRecentSearches() {
        viewModelScope.launch { repository.clearRecentSearches() }
    }

    fun selectGenre(genre: Genre) {
        selectedGenreFlow.value = genre
    }

    fun clearFilters() {
        searchQueryFlow.value = ""
        selectedGenreFlow.value = Genre.ALL
    }

    fun updateNovelSearchQuery(query: String) {
        novelSearchQueryFlow.value = query
    }

    fun selectNovelGenre(genre: NovelGenre) {
        selectedNovelGenreFlow.value = genre
    }

    fun clearNovelFilters() {
        novelSearchQueryFlow.value = ""
        selectedNovelGenreFlow.value = NovelGenre.ALL
    }

    fun toggleWatchlist(movieId: String) {
        val currentlySaved = movieId in uiState.value.watchlistIds
        viewModelScope.launch {
            repository.toggleWatchlist(movieId, currentlySaved)
            _events.tryEmit(if (currentlySaved) "Removed from My List" else "Added to My List")
        }
    }

    fun toggleMovieReaction(movieId: String, target: MovieReaction) {
        val current = uiState.value.reactionFor(movieId)
        val next = if (current == target) MovieReaction.NONE else target
        viewModelScope.launch {
            repository.setMovieReaction(movieId, next)
            _events.tryEmit(
                when (next) {
                    MovieReaction.LIKE -> "Saved thumbs up — recommendations tuned"
                    MovieReaction.DISLIKE -> "Noted — showing fewer films like this"
                    MovieReaction.NONE -> "Reaction cleared"
                },
            )
        }
    }

    fun downloadMovie(movie: Movie) {
        if (!movie.allowOfflineDownload || movie.downloadableUrl() == null) {
            _events.tryEmit("Offline download is not allowed for this title")
            return
        }
        if (downloadJobs[movie.id]?.isActive == true) return
        _events.tryEmit("Downloading ${movie.title} for offline viewing…")
        val job = viewModelScope.launch {
            val result = repository.downloadMovie(movie)
            if (result.isSuccess) {
                _events.tryEmit("${movie.title} saved for offline viewing")
            } else {
                _events.tryEmit("Download failed. Check your connection.")
            }
            downloadJobs.remove(movie.id)
        }
        downloadJobs[movie.id] = job
    }

    fun cancelOrRemoveDownload(movieId: String) {
        downloadJobs[movieId]?.cancel()
        downloadJobs.remove(movieId)
        viewModelScope.launch {
            repository.removeDownloadedMovie(movieId)
            _events.tryEmit("Offline video removed")
        }
    }

    fun submitTitleRequest(title: String, mediaType: String, note: String): Boolean {
        val clean = title.trim()
        if (clean.length < 2) return false
        val duplicate = uiState.value.titleRequests.any {
            it.title.equals(clean, ignoreCase = true) && it.mediaType.equals(mediaType, ignoreCase = true)
        }
        if (duplicate) {
            _events.tryEmit("You already requested that title")
            return false
        }
        viewModelScope.launch {
            repository.addTitleRequest(clean, mediaType, note.take(120))
            _events.tryEmit("Request saved")
        }
        return true
    }

    fun deleteTitleRequest(requestId: String) {
        viewModelScope.launch { repository.deleteTitleRequest(requestId) }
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

    fun saveReadingProgress(novelId: String, chapterIndex: Int, scrollOffset: Int, chapterCount: Int) {
        viewModelScope.launch {
            repository.saveReadingProgress(novelId, chapterIndex, scrollOffset, chapterCount)
        }
    }

    fun toggleNovelBookmark(novel: Novel, chapterIndex: Int) {
        val currentlyBookmarked = uiState.value.isChapterBookmarked(novel.id, chapterIndex)
        viewModelScope.launch {
            repository.toggleNovelBookmark(novel, chapterIndex, currentlyBookmarked)
            _events.tryEmit(if (currentlyBookmarked) "Bookmark removed" else "Chapter bookmarked")
        }
    }

    fun removeBookmark(bookmarkId: String) {
        viewModelScope.launch {
            repository.removeBookmark(bookmarkId)
            _events.tryEmit("Bookmark removed")
        }
    }

    fun toggleNovelOffline(novel: Novel) {
        val currentlyOffline = uiState.value.isNovelOffline(novel.id)
        viewModelScope.launch {
            repository.setNovelSavedOffline(novel, save = !currentlyOffline)
            _events.tryEmit(
                if (currentlyOffline) "Removed offline copy"
                else "Saved on device for offline reading",
            )
        }
    }

    fun setPreferencesSheetVisible(visible: Boolean) {
        preferencesSheetFlow.value = visible
    }

    fun setTastePickerVisible(visible: Boolean) {
        tastePickerSheetFlow.value = visible
    }

    fun setRequestSheetVisible(visible: Boolean) {
        requestSheetFlow.value = visible
    }

    fun savePreferredGenres(genres: Set<Genre>) {
        viewModelScope.launch {
            repository.setPreferredGenres(genres)
            tastePickerSheetFlow.value = false
            _events.tryEmit(
                if (genres.isEmpty()) "Recommendations reset to watch history"
                else "Updated your taste profile",
            )
        }
    }

    fun setAutoplayNext(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoplayNext(enabled) }
    }

    fun setPreferHighQuality(enabled: Boolean) {
        viewModelScope.launch { repository.setPreferHighQuality(enabled) }
    }

    fun setDataSaverEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDataSaverEnabled(enabled)
            _events.tryEmit(
                if (enabled) "Data Saver on — capped at 480p to save mobile data"
                else "Data Saver off — adaptive HD enabled",
            )
        }
    }

    fun setCaptionsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setCaptionsEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun setReaderFontSize(sizeSp: Float) {
        viewModelScope.launch { repository.setReaderFontSize(sizeSp) }
    }

    fun setReaderTheme(theme: ReaderTheme) {
        viewModelScope.launch { repository.setReaderTheme(theme) }
    }

    fun setTtsSpeechRate(rate: Float) {
        viewModelScope.launch { repository.setTtsSpeechRate(rate) }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            repository.setAppLanguage(language)
            _events.tryEmit(
                when (language) {
                    AppLanguage.KISWAHILI -> "Lugha imebadilishwa kuwa Kiswahili"
                    AppLanguage.ENGLISH -> "Language switched to English"
                    AppLanguage.SYSTEM -> "Using system language"
                },
            )
        }
    }

    fun setNewReleaseNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNewReleaseNotificationsEnabled(enabled)
            if (enabled) {
                val latest = uiState.value.newReleases.firstOrNull()?.title ?: uiState.value.spotlight.title
                NotificationHelper.sendOptInConfirmation(getApplication(), latest)
                _events.tryEmit("New release alerts enabled")
            } else {
                _events.tryEmit("New release alerts turned off")
            }
        }
    }

    companion object {
        fun buildSearchSuggestions(catalog: List<Movie>, query: String, limit: Int = 5): List<SearchSuggestion> {
            val normalized = query.trim().lowercase()
            if (normalized.isEmpty()) return emptyList()

            val results = mutableListOf<SearchSuggestion>()
            catalog.forEach { movie ->
                if (movie.title.lowercase().contains(normalized)) {
                    results.add(
                        SearchSuggestion(
                            label = movie.title,
                            subtitle = "${movie.primaryGenre} • ${movie.year}",
                            movieId = movie.id,
                        ),
                    )
                }
            }
            Genre.entries
                .filter { it != Genre.ALL && it.label.lowercase().contains(normalized) }
                .forEach { genre ->
                    results.add(
                        SearchSuggestion(
                            label = genre.label,
                            subtitle = "Genre",
                            genre = genre,
                        ),
                    )
                }
            catalog
                .map { it.director }
                .distinct()
                .filter { it.lowercase().contains(normalized) }
                .forEach { director ->
                    results.add(
                        SearchSuggestion(
                            label = director,
                            subtitle = "Director",
                        ),
                    )
                }

            return results.distinctBy { "${it.label}|${it.subtitle}" }.take(limit)
        }

        fun filterNovels(novels: List<Novel>, query: String, genre: NovelGenre): List<Novel> {
            val normalized = query.trim().lowercase()
            return novels.filter { novel ->
                val matchesGenre = genre == NovelGenre.ALL || genre in novel.genres
                val matchesQuery = normalized.isEmpty() ||
                    novel.title.lowercase().contains(normalized) ||
                    novel.author.lowercase().contains(normalized) ||
                    novel.synopsis.lowercase().contains(normalized) ||
                    novel.genres.any { it.label.lowercase().contains(normalized) }
                matchesGenre && matchesQuery
            }
        }
    }
}
