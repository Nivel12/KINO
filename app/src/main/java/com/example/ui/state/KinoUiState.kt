package com.example.ui.state

import androidx.compose.runtime.Immutable
import com.example.data.local.PlaybackSettings
import com.example.data.model.DownloadedVideoInfo
import com.example.data.model.Genre
import com.example.data.model.Movie
import com.example.data.model.MovieReaction
import com.example.data.model.Novel
import com.example.data.model.NovelBookmark
import com.example.data.model.NovelGenre
import com.example.data.model.ReadingProgress
import com.example.data.model.RecommendedMovie
import com.example.data.model.TasteProfile
import com.example.data.model.TitleRequest
import com.example.data.model.VideoDownloadProgress
import com.example.data.model.WatchProgress
import com.example.data.remote.FreeBookSource
import com.example.data.remote.FreeBookTopic
import com.example.data.remote.FreeEbookItem

@Immutable
data class ContinueWatchingItem(
    val movie: Movie,
    val progress: WatchProgress,
)

@Immutable
data class ContinueReadingItem(
    val novel: Novel,
    val progress: ReadingProgress,
)

@Immutable
data class SearchSuggestion(
    val label: String,
    val subtitle: String,
    val movieId: String? = null,
    val genre: Genre? = null,
)

@Immutable
data class KinoUiState(
    val spotlight: Movie,
    val allFilms: List<Movie>,
    val trendingFilms: List<Movie> = emptyList(),
    val newReleases: List<Movie> = emptyList(),
    val popularThisWeek: List<Movie> = emptyList(),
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
    val searchSuggestions: List<SearchSuggestion> = emptyList(),
    val filteredFilms: List<Movie> = allFilms,
    val settings: PlaybackSettings = PlaybackSettings(),
    val showPreferencesSheet: Boolean = false,
    val showTastePickerSheet: Boolean = false,
    // Phase 2: Novels
    val allNovels: List<Novel> = emptyList(),
    val trendingNovels: List<Novel> = emptyList(),
    val offlineNovels: List<Novel> = emptyList(),
    val offlineNovelIds: Set<String> = emptySet(),
    val novelSearchQuery: String = "",
    val selectedNovelGenre: NovelGenre = NovelGenre.ALL,
    val filteredNovels: List<Novel> = emptyList(),
    val readingProgressByNovelId: Map<String, ReadingProgress> = emptyMap(),
    val continueReading: List<ContinueReadingItem> = emptyList(),
    val novelBookmarks: List<NovelBookmark> = emptyList(),
    // Free Ebooks (Project Gutenberg, Open Library & local .txt import)
    val freeLibrarySource: FreeBookSource = FreeBookSource.GUTENBERG,
    val freeLibraryTopic: FreeBookTopic = FreeBookTopic.POPULAR,
    val freeLibraryItems: List<FreeEbookItem> = emptyList(),
    val freeLibraryNextPageToken: String? = null,
    val downloadingFreeBookIds: Set<String> = emptySet(),
    val isSearchingFreeLibrary: Boolean = false,
    val isLoadingMoreFreeLibrary: Boolean = false,
    val isImportingLocalBook: Boolean = false,
    val freeLibraryNotice: String? = null,
    // Phase 3: Engagement
    val reactionsByMovieId: Map<String, MovieReaction> = emptyMap(),
    val titleRequests: List<TitleRequest> = emptyList(),
    val downloadedVideos: Map<String, DownloadedVideoInfo> = emptyMap(),
    val activeDownloads: Map<String, VideoDownloadProgress> = emptyMap(),
    val previewMovie: Movie? = null,
    val showRequestSheet: Boolean = false,
) {
    val hasPersonalizationSignal: Boolean
        get() = tasteProfile.preferredGenres.isNotEmpty() ||
            tasteProfile.watchedCount > 0 ||
            tasteProfile.savedCount > 0

    fun isSaved(movieId: String): Boolean = movieId in watchlistIds
    fun progressFor(movieId: String): WatchProgress? = progressByMovieId[movieId]
    fun reactionFor(movieId: String): MovieReaction = reactionsByMovieId[movieId] ?: MovieReaction.NONE
    fun isDownloaded(movieId: String): Boolean = movieId in downloadedVideos
    fun downloadProgressFor(movieId: String): VideoDownloadProgress? = activeDownloads[movieId]
    fun readingProgressFor(novelId: String): ReadingProgress? = readingProgressByNovelId[novelId]
    fun isNovelOffline(novelId: String): Boolean = novelId in offlineNovelIds
    fun bookmarksForNovel(novelId: String): List<NovelBookmark> = novelBookmarks.filter { it.novelId == novelId }
    fun isChapterBookmarked(novelId: String, chapterIndex: Int): Boolean {
        val targetId = NovelBookmark.idFor(novelId, chapterIndex)
        return novelBookmarks.any { it.id == targetId }
    }
}


