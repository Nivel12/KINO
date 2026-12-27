package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watchlist")
data class WatchlistEntity(
    @PrimaryKey val movieId: String,
    val addedAtMs: Long,
)

@Entity(tableName = "watch_progress")
data class WatchProgressEntity(
    @PrimaryKey val movieId: String,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAtMs: Long,
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
    @PrimaryKey val novelId: String,
    val chapterIndex: Int,
    val scrollOffset: Int,
    val chapterCount: Int,
    val updatedAtMs: Long,
)

@Entity(tableName = "novel_bookmarks")
data class NovelBookmarkEntity(
    @PrimaryKey val id: String,
    val novelId: String,
    val chapterIndex: Int,
    val chapterTitle: String,
    val note: String,
    val createdAtMs: Long,
)

@Entity(tableName = "offline_novels")
data class OfflineNovelEntity(
    @PrimaryKey val novelId: String,
    val savedAtMs: Long,
)

@Entity(tableName = "movie_reactions")
data class MovieReactionEntity(
    @PrimaryKey val movieId: String,
    val reactionCode: Int, // 1 like, -1 dislike
    val updatedAtMs: Long,
)

@Entity(tableName = "title_requests")
data class TitleRequestEntity(
    @PrimaryKey val id: String,
    val title: String,
    val mediaType: String,
    val note: String,
    val createdAtMs: Long,
)

@Entity(tableName = "downloaded_videos")
data class DownloadedVideoEntity(
    @PrimaryKey val movieId: String,
    val filePath: String,
    val sizeBytes: Long,
    val downloadedAtMs: Long,
)


