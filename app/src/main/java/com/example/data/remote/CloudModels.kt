package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class CloudVideo(
    @DocumentId val id: String = "",
    val title: String = "",
    val director: String = "",
    val synopsis: String = "",
    val streamUrl: String = "",
    val downloadUrl: String = "",
    val posterUrl: String = "",
    val genres: List<String> = emptyList(),
    val year: Long = 2026L,
    val durationMinutes: Long = 10L,
    val maturityRating: String = "PG",
    val allowOffline: Boolean = false,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudNovel(
    @DocumentId val id: String = "",
    val title: String = "",
    val author: String = "",
    val synopsis: String = "",
    val coverUrl: String = "",
    val genres: List<String> = emptyList(),
    val year: Long = 2026L,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class CloudChapter(
    @DocumentId val id: String = "",
    val novelId: String = "",
    val number: Long = 1L,
    val title: String = "",
    val body: String = "",
    val estimatedMinutes: Long = 5L,
    val published: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AnalyticsEventDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val movieId: String = "",
    val movieTitle: String = "",
    val eventType: String = "view",
    val detail: String = "",
    val durationMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WatchPartyRoomDoc(
    @DocumentId val id: String = "",
    val hostUid: String = "",
    val movieId: String = "",
    val movieTitle: String = "",
    val positionMs: Long = 0L,
    val playing: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WatchPartyMessageDoc(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
)

data class MovieAnalyticsSummary(
    val movieId: String,
    val movieTitle: String,
    val views: Int,
    val bufferCount: Int,
    val totalBufferMs: Long,
    val errorCount: Int,
)
