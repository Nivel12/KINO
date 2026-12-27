package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface KinoDao {
    @Query("SELECT movieId FROM watchlist ORDER BY addedAtMs DESC")
    fun observeWatchlistIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWatchlist(entry: WatchlistEntity)

    @Query("DELETE FROM watchlist WHERE movieId = :movieId")
    suspend fun removeFromWatchlist(movieId: String)

    @Query("SELECT * FROM watch_progress ORDER BY updatedAtMs DESC")
    fun observeWatchProgress(): Flow<List<WatchProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(entry: WatchProgressEntity)

    @Query("DELETE FROM watch_progress WHERE movieId = :movieId")
    suspend fun deleteProgress(movieId: String)

    @Query("DELETE FROM watch_progress")
    suspend fun clearAllProgress()

    @Query("SELECT * FROM reading_progress ORDER BY updatedAtMs DESC")
    fun observeReadingProgress(): Flow<List<ReadingProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReadingProgress(entry: ReadingProgressEntity)

    @Query("DELETE FROM reading_progress WHERE novelId = :novelId")
    suspend fun deleteReadingProgress(novelId: String)

    @Query("SELECT * FROM novel_bookmarks ORDER BY createdAtMs DESC")
    fun observeNovelBookmarks(): Flow<List<NovelBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBookmark(entry: NovelBookmarkEntity)

    @Query("DELETE FROM novel_bookmarks WHERE id = :bookmarkId")
    suspend fun deleteBookmark(bookmarkId: String)

    @Query("SELECT novelId FROM offline_novels ORDER BY savedAtMs DESC")
    fun observeOfflineNovelIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markNovelOffline(entry: OfflineNovelEntity)

    @Query("DELETE FROM offline_novels WHERE novelId = :novelId")
    suspend fun unmarkNovelOffline(novelId: String)

    @Query("SELECT * FROM movie_reactions")
    fun observeMovieReactions(): Flow<List<MovieReactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMovieReaction(entry: MovieReactionEntity)

    @Query("DELETE FROM movie_reactions WHERE movieId = :movieId")
    suspend fun deleteMovieReaction(movieId: String)

    @Query("SELECT * FROM title_requests ORDER BY createdAtMs DESC")
    fun observeTitleRequests(): Flow<List<TitleRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTitleRequest(entry: TitleRequestEntity)

    @Query("DELETE FROM title_requests WHERE id = :requestId")
    suspend fun deleteTitleRequest(requestId: String)

    @Query("SELECT * FROM downloaded_videos ORDER BY downloadedAtMs DESC")
    fun observeDownloadedVideos(): Flow<List<DownloadedVideoEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDownloadedVideo(entry: DownloadedVideoEntity)

    @Query("DELETE FROM downloaded_videos WHERE movieId = :movieId")
    suspend fun deleteDownloadedVideo(movieId: String)
}


