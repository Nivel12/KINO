package com.example.data.repository

import android.content.Context
import com.example.data.local.DownloadedVideoEntity
import com.example.data.local.KinoDao
import com.example.data.local.MovieReactionEntity
import com.example.data.local.NovelBookmarkEntity
import com.example.data.local.OfflineNovelEntity
import com.example.data.local.OfflineVideoManager
import com.example.data.local.PlaybackPreferences
import com.example.data.local.PlaybackSettings
import com.example.data.local.ReadingProgressEntity
import com.example.data.local.TitleRequestEntity
import com.example.data.local.WatchProgressEntity
import com.example.data.local.WatchlistEntity
import com.example.data.model.AppLanguage
import com.example.data.model.DownloadedVideoInfo
import com.example.data.model.Movie
import com.example.data.model.MovieCatalog
import com.example.data.model.MovieReaction
import com.example.data.model.Novel
import com.example.data.model.NovelBookmark
import com.example.data.model.NovelCatalog
import com.example.data.model.ReaderTheme
import com.example.data.model.ReadingProgress
import com.example.data.model.TitleRequest
import com.example.data.model.VideoDownloadProgress
import com.example.data.model.WatchProgress
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.remote.FreeBookSource
import com.example.data.remote.FreeBookTopic
import com.example.data.remote.FreeEbookCache
import com.example.data.remote.FreeEbookItem
import com.example.data.remote.FreeLibraryPage
import com.example.data.remote.FreeLibraryService
import com.example.data.remote.OpenLibraryService
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class KinoRepository(
    private val dao: KinoDao,
    private val preferences: PlaybackPreferences,
    private val appContext: Context? = null,
) {
    private val videoManager: OfflineVideoManager? = appContext?.let { OfflineVideoManager(it) }
    private val freeEbookCache: FreeEbookCache? = appContext?.let { FreeEbookCache(it) }
    private val _cachedFreeBooks = MutableStateFlow<List<Novel>>(emptyList())
    val cachedFreeBooks: StateFlow<List<Novel>> = _cachedFreeBooks.asStateFlow()

    val catalog: List<Movie> = MovieCatalog.films
    val spotlight: Movie = MovieCatalog.spotlight
    val novels: List<Novel> = NovelCatalog.novels

    suspend fun loadCachedFreeBooks() {
        val loaded = withContext(Dispatchers.IO) {
            freeEbookCache?.loadAllCachedNovels().orEmpty()
        }
        _cachedFreeBooks.value = loaded
    }

    suspend fun downloadFreeEbook(item: FreeEbookItem): Result<Novel> {
        val ctx = appContext ?: return Result.failure(IllegalStateException("Storage unavailable"))
        val result = FreeLibraryService.downloadAndParse(ctx, item)
        result.getOrNull()?.let { novel ->
            val current = _cachedFreeBooks.value.filterNot { it.id == novel.id }.toMutableList()
            current.add(0, novel)
            _cachedFreeBooks.value = current
            dao.markNovelOffline(
                OfflineNovelEntity(
                    novelId = novel.id,
                    savedAtMs = System.currentTimeMillis(),
                ),
            )
        }
        return result
    }

    suspend fun searchFreeLibrary(query: String): Result<List<FreeEbookItem>> =
        FreeLibraryService.searchGutendex(query)

    suspend fun browseFreeLibrary(
        source: FreeBookSource,
        query: String,
        topic: FreeBookTopic,
        pageToken: String? = null,
    ): Result<FreeLibraryPage> = when (source) {
        FreeBookSource.OPEN_LIBRARY -> {
            val parsedPage = if (pageToken != null && pageToken.startsWith("openlibrary:page:")) {
                pageToken.removePrefix("openlibrary:page:").substringBefore(':').toIntOrNull() ?: 1
            } else {
                1
            }
            val effectiveQuery = if (pageToken != null && pageToken.startsWith("openlibrary:page:")) {
                pageToken.removePrefix("openlibrary:page:").substringAfter(':', query)
            } else {
                query
            }
            OpenLibraryService.search(query = effectiveQuery, topic = topic, page = parsedPage)
        }
        else -> FreeLibraryService.browseGutendex(query = query, topic = topic, pageUrl = pageToken)
    }

    suspend fun importLocalEbook(uri: Uri): Result<Novel> = withContext(Dispatchers.IO) {
        runCatching {
            val ctx = appContext ?: error("Storage unavailable")
            val cache = freeEbookCache ?: error("Cache unavailable")
            val displayName = ctx.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }.orEmpty()
            val cleanedTitle = displayName
                .replace(Regex("""\.txt$""", RegexOption.IGNORE_CASE), "")
                .replace('_', ' ')
                .replace('-', ' ')
                .replace(Regex("""\s+"""), " ")
                .trim()
                .ifBlank { "Imported Book" }

            val maxBytes = 3_500_000
            val bytes = ByteArrayOutputStream().use { out ->
                val stream = ctx.contentResolver.openInputStream(uri)
                    ?: error("Could not open selected file")
                stream.use { input ->
                    val buf = ByteArray(8_192)
                    var total = 0
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > maxBytes) {
                            val allowed = read - (total - maxBytes)
                            if (allowed > 0) out.write(buf, 0, allowed)
                            break
                        }
                        out.write(buf, 0, read)
                    }
                }
                out.toByteArray()
            }
            val rawText = bytes.toString(Charsets.UTF_8)
            require(rawText.isNotBlank()) { "Selected file is empty" }

            val novel = cache.saveLocalImport(
                title = cleanedTitle,
                author = "Personal Import",
                rawText = rawText,
            )
            val current = _cachedFreeBooks.value.filterNot { it.id == novel.id }.toMutableList()
            current.add(0, novel)
            _cachedFreeBooks.value = current
            dao.markNovelOffline(
                OfflineNovelEntity(
                    novelId = novel.id,
                    savedAtMs = System.currentTimeMillis(),
                ),
            )
            novel
        }
    }

    suspend fun exportNovelToUri(novel: Novel, destinationUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val ctx = appContext ?: error("Storage unavailable")
            val text = novel.toOfflineBundleText()
            val out = ctx.contentResolver.openOutputStream(destinationUri)
                ?: error("Could not open destination file")
            out.use { stream ->
                stream.write(text.toByteArray(Charsets.UTF_8))
                stream.flush()
            }
        }
    }

    suspend fun exportMovieToUri(movie: Movie, destinationUri: Uri): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val ctx = appContext ?: error("Storage unavailable")
            val localFile = videoManager?.existingFileOrNull(movie.id)
                ?: error("Download the video inside Kino first")
            val out = ctx.contentResolver.openOutputStream(destinationUri)
                ?: error("Could not open destination file")
            localFile.inputStream().use { input ->
                out.use { output ->
                    input.copyTo(output, bufferSize = 16 * 1024)
                    output.flush()
                }
            }
        }
    }

    val watchlistIds: Flow<Set<String>> =
        dao.observeWatchlistIds().map { it.toSet() }

    val watchlistIdOrder: Flow<List<String>> =
        dao.observeWatchlistIds()

    val watchProgressList: Flow<List<WatchProgress>> =
        dao.observeWatchProgress().map { entities ->
            entities.map { entity ->
                WatchProgress(
                    movieId = entity.movieId,
                    positionMs = entity.positionMs,
                    durationMs = entity.durationMs,
                    updatedAtMs = entity.updatedAtMs,
                )
            }
        }

    val readingProgressList: Flow<List<ReadingProgress>> =
        dao.observeReadingProgress().map { entities ->
            entities.map { entity ->
                ReadingProgress(
                    novelId = entity.novelId,
                    chapterIndex = entity.chapterIndex,
                    scrollOffset = entity.scrollOffset,
                    chapterCount = entity.chapterCount,
                    updatedAtMs = entity.updatedAtMs,
                )
            }
        }

    val novelBookmarks: Flow<List<NovelBookmark>> =
        dao.observeNovelBookmarks().map { entities ->
            entities.map { entity ->
                NovelBookmark(
                    id = entity.id,
                    novelId = entity.novelId,
                    chapterIndex = entity.chapterIndex,
                    chapterTitle = entity.chapterTitle,
                    note = entity.note,
                    createdAtMs = entity.createdAtMs,
                )
            }
        }

    val offlineNovelIds: Flow<Set<String>> =
        dao.observeOfflineNovelIds().map { it.toSet() }

    val reactionsByMovieId: Flow<Map<String, MovieReaction>> =
        dao.observeMovieReactions().map { entities ->
            entities.associate { it.movieId to MovieReaction.fromCode(it.reactionCode) }
        }

    val titleRequests: Flow<List<TitleRequest>> =
        dao.observeTitleRequests().map { entities ->
            entities.map { entity ->
                TitleRequest(
                    id = entity.id,
                    title = entity.title,
                    mediaType = entity.mediaType,
                    note = entity.note,
                    createdAtMs = entity.createdAtMs,
                )
            }
        }

    val downloadedVideos: Flow<Map<String, DownloadedVideoInfo>> =
        dao.observeDownloadedVideos().map { entities ->
            entities.mapNotNull { entity ->
                val f = File(entity.filePath)
                if (f.exists() && f.length() > 1024L) {
                    entity.movieId to DownloadedVideoInfo(
                        movieId = entity.movieId,
                        filePath = entity.filePath,
                        sizeBytes = f.length(),
                        downloadedAtMs = entity.downloadedAtMs,
                    )
                } else {
                    null
                }
            }.toMap()
        }

    val activeDownloadProgress: StateFlow<Map<String, VideoDownloadProgress>>?
        get() = videoManager?.progress

    val playbackSettings: Flow<PlaybackSettings> = preferences.settings

    fun findMovie(id: String): Movie? = MovieCatalog.byId(id)

    fun findNovel(id: String): Novel? =
        NovelCatalog.findById(id) ?: _cachedFreeBooks.value.firstOrNull { it.id == id }

    fun localVideoFile(movieId: String): File? = videoManager?.existingFileOrNull(movieId)

    fun relatedMovies(movie: Movie): List<Movie> = MovieCatalog.relatedTo(movie)

    fun relatedMoviesForUser(movie: Movie, preferredGenres: Set<com.example.data.model.Genre>): List<Movie> =
        com.example.data.model.RecommendationEngine.relatedForMovie(
            target = movie,
            catalog = catalog,
            preferredGenres = preferredGenres,
        )

    suspend fun toggleWatchlist(movieId: String, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.removeFromWatchlist(movieId)
        } else {
            dao.addToWatchlist(WatchlistEntity(movieId = movieId, addedAtMs = System.currentTimeMillis()))
        }
    }

    suspend fun saveProgress(movieId: String, positionMs: Long, durationMs: Long) {
        if (durationMs <= 0L) return
        val safePosition = positionMs.coerceIn(0L, durationMs)
        dao.upsertProgress(
            WatchProgressEntity(
                movieId = movieId,
                positionMs = safePosition,
                durationMs = durationMs,
                updatedAtMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun removeProgress(movieId: String) {
        dao.deleteProgress(movieId)
    }

    suspend fun clearAllProgress() {
        dao.clearAllProgress()
    }

    suspend fun saveReadingProgress(novelId: String, chapterIndex: Int, scrollOffset: Int, chapterCount: Int) {
        if (chapterCount <= 0) return
        dao.upsertReadingProgress(
            ReadingProgressEntity(
                novelId = novelId,
                chapterIndex = chapterIndex.coerceIn(0, chapterCount - 1),
                scrollOffset = scrollOffset.coerceAtLeast(0),
                chapterCount = chapterCount,
                updatedAtMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun toggleNovelBookmark(novel: Novel, chapterIndex: Int, currentlyBookmarked: Boolean) {
        val id = NovelBookmark.idFor(novel.id, chapterIndex)
        if (currentlyBookmarked) {
            dao.deleteBookmark(id)
        } else {
            val chapter = novel.chapters.getOrNull(chapterIndex) ?: return
            dao.upsertBookmark(
                NovelBookmarkEntity(
                    id = id,
                    novelId = novel.id,
                    chapterIndex = chapterIndex,
                    chapterTitle = chapter.title,
                    note = chapter.paragraphs.firstOrNull()?.take(90).orEmpty(),
                    createdAtMs = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun removeBookmark(bookmarkId: String) {
        dao.deleteBookmark(bookmarkId)
    }

    suspend fun setNovelSavedOffline(novel: Novel, save: Boolean) {
        withContext(Dispatchers.IO) {
            val dir = appContext?.let { File(it.filesDir, "offline_novels") }
            val file = dir?.let { File(it, "${novel.id}.txt") }
            if (save) {
                if (dir != null && !dir.exists()) dir.mkdirs()
                file?.writeText(novel.toOfflineBundleText())
                dao.markNovelOffline(
                    OfflineNovelEntity(
                        novelId = novel.id,
                        savedAtMs = System.currentTimeMillis(),
                    ),
                )
            } else {
                file?.delete()
                if (novel.id.startsWith("pg_") ||
                    novel.id.startsWith("ol_") ||
                    novel.id.startsWith("local_")
                ) {
                    freeEbookCache?.deleteBookById(novel.id)
                    _cachedFreeBooks.value = _cachedFreeBooks.value.filterNot { it.id == novel.id }
                }
                dao.unmarkNovelOffline(novel.id)
            }
        }
    }

    suspend fun setMovieReaction(movieId: String, reaction: MovieReaction) {
        if (reaction == MovieReaction.NONE) {
            dao.deleteMovieReaction(movieId)
        } else {
            dao.upsertMovieReaction(
                MovieReactionEntity(
                    movieId = movieId,
                    reactionCode = reaction.code,
                    updatedAtMs = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun addTitleRequest(title: String, mediaType: String, note: String) {
        dao.upsertTitleRequest(
            TitleRequestEntity(
                id = UUID.randomUUID().toString(),
                title = title.trim(),
                mediaType = mediaType,
                note = note.trim(),
                createdAtMs = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteTitleRequest(requestId: String) {
        dao.deleteTitleRequest(requestId)
    }

    suspend fun downloadMovie(movie: Movie): Result<File> {
        val manager = videoManager ?: return Result.failure(IllegalStateException("Storage unavailable"))
        val result = manager.download(movie)
        result.getOrNull()?.let { file ->
            dao.upsertDownloadedVideo(
                DownloadedVideoEntity(
                    movieId = movie.id,
                    filePath = file.absolutePath,
                    sizeBytes = file.length(),
                    downloadedAtMs = System.currentTimeMillis(),
                ),
            )
        }
        return result
    }

    suspend fun removeDownloadedMovie(movieId: String) {
        withContext(Dispatchers.IO) {
            videoManager?.delete(movieId)
            dao.deleteDownloadedVideo(movieId)
        }
    }

    suspend fun setAutoplayNext(enabled: Boolean) = preferences.setAutoplayNext(enabled)
    suspend fun setPreferHighQuality(enabled: Boolean) = preferences.setPreferHighQuality(enabled)
    suspend fun setDataSaverEnabled(enabled: Boolean) = preferences.setDataSaverEnabled(enabled)
    suspend fun setCaptionsEnabled(enabled: Boolean) = preferences.setCaptionsEnabled(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = preferences.setHapticsEnabled(enabled)
    suspend fun togglePreferredGenre(genre: com.example.data.model.Genre) = preferences.togglePreferredGenre(genre)
    suspend fun setPreferredGenres(genres: Set<com.example.data.model.Genre>) = preferences.setPreferredGenres(genres)
    suspend fun addRecentSearch(query: String) = preferences.addRecentSearch(query)
    suspend fun removeRecentSearch(query: String) = preferences.removeRecentSearch(query)
    suspend fun clearRecentSearches() = preferences.clearRecentSearches()
    suspend fun setReaderFontSize(sizeSp: Float) = preferences.setReaderFontSize(sizeSp)
    suspend fun setReaderTheme(theme: ReaderTheme) = preferences.setReaderTheme(theme)
    suspend fun setTtsSpeechRate(rate: Float) = preferences.setTtsSpeechRate(rate)
    suspend fun setAppLanguage(language: AppLanguage) = preferences.setAppLanguage(language)
    suspend fun setNewReleaseNotificationsEnabled(enabled: Boolean) =
        preferences.setNewReleaseNotificationsEnabled(enabled)
}
