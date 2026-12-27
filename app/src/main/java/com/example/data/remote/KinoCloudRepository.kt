package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.util.ClientRateLimiter
import com.example.util.SecurityValidator
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class KinoCloudRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private val auth = Firebase.auth
    private val adminMutationLimiter = ClientRateLimiter(maxRequests = 8, windowMs = 15_000L)
    private val analyticsLimiter = ClientRateLimiter(maxRequests = 20, windowMs = 60_000L)
    private val partyMessageLimiter = ClientRateLimiter(maxRequests = 1, windowMs = 2_000L)

    companion object {
        const val BOOTSTRAPPED_ADMIN_EMAIL = "nehemiahlevi8@gmail.com"
        const val COLLECTION_ADMINS = "admins"
        const val COLLECTION_VIDEOS = "catalog_videos"
        const val COLLECTION_NOVELS = "catalog_novels"
        const val SUBCOLLECTION_CHAPTERS = "chapters"
        const val COLLECTION_ANALYTICS = "analytics_events"
        const val COLLECTION_PARTIES = "watch_parties"
        const val SUBCOLLECTION_MESSAGES = "messages"
    }

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google first.")

    suspend fun verifyCurrentUserIsAdmin(): Result<Boolean> {
        val user = auth.currentUser ?: return Result.success(false)
        if (user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified) {
            return Result.success(true)
        }
        val path = "$COLLECTION_ADMINS/${user.uid}"
        return try {
            val doc = db.collection(COLLECTION_ADMINS).document(user.uid).get().await()
            Result.success(doc.exists())
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            if (e.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                Result.success(false)
            } else {
                handleFirestoreError(e, OperationType.GET, path)
                Result.failure(e)
            }
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    // --- Admin Catalog: Videos ---
    fun observeAdminVideos(): Flow<List<CloudVideo>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection(COLLECTION_VIDEOS)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(CloudVideo::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, COLLECTION_VIDEOS, uid)
                    throw error
                },
        )
    }

    suspend fun saveCloudVideo(
        existingId: String? = null,
        title: String,
        director: String,
        synopsis: String,
        streamUrl: String,
        downloadUrl: String,
        posterUrl: String,
        genres: List<String>,
        year: Int,
        durationMinutes: Int,
        maturityRating: String,
        allowOffline: Boolean,
        published: Boolean,
    ): Result<String> {
        val docId = existingId?.takeIf { SecurityValidator.isValidId(it) }
            ?: SecurityValidator.slugifyId(title)
        val path = "$COLLECTION_VIDEOS/$docId"
        return try {
            val uid = requireUserId()
            if (!adminMutationLimiter.allow()) {
                return Result.failure(
                    IllegalStateException("Too many changes. Try again in ${adminMutationLimiter.retryAfterSeconds()}s."),
                )
            }
            val check = SecurityValidator.validateVideoUpload(
                title = title,
                director = director,
                synopsis = synopsis,
                streamUrl = streamUrl,
                downloadUrl = downloadUrl,
                posterUrl = posterUrl,
                year = year,
                durationMinutes = durationMinutes,
                maturityRating = maturityRating,
                genres = genres,
            )
            if (!check.valid) {
                return Result.failure(IllegalArgumentException(check.errorMessage ?: "Invalid video data"))
            }

            val ref = db.collection(COLLECTION_VIDEOS).document(docId)
            if (existingId != null) {
                val updates = mutableMapOf<String, Any>(
                    "title" to title.trim(),
                    "director" to director.trim(),
                    "synopsis" to synopsis.trim(),
                    "streamUrl" to streamUrl.trim(),
                    "genres" to genres.take(6),
                    "year" to year.toLong(),
                    "durationMinutes" to durationMinutes.toLong(),
                    "maturityRating" to maturityRating,
                    "allowOffline" to allowOffline,
                    "published" to published,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (downloadUrl.isNotBlank()) updates["downloadUrl"] = downloadUrl.trim()
                if (posterUrl.isNotBlank()) updates["posterUrl"] = posterUrl.trim()
                ref.update(updates).await()
            } else {
                val payload = buildMap<String, Any> {
                    put("title", title.trim())
                    put("director", director.trim())
                    put("synopsis", synopsis.trim())
                    put("streamUrl", streamUrl.trim())
                    if (downloadUrl.isNotBlank()) put("downloadUrl", downloadUrl.trim())
                    if (posterUrl.isNotBlank()) put("posterUrl", posterUrl.trim())
                    put("genres", genres.take(6))
                    put("year", year.toLong())
                    put("durationMinutes", durationMinutes.toLong())
                    put("maturityRating", maturityRating)
                    put("allowOffline", allowOffline)
                    put("published", published)
                    put("createdBy", uid)
                    put("createdAt", FieldValue.serverTimestamp())
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                ref.set(payload).await()
            }
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (existingId == null) OperationType.CREATE else OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleVideoPublished(videoId: String, published: Boolean): Result<Unit> {
        val path = "$COLLECTION_VIDEOS/$videoId"
        return try {
            requireUserId()
            if (!adminMutationLimiter.allow()) {
                return Result.failure(IllegalStateException("Rate limit active. Please wait a moment."))
            }
            db.collection(COLLECTION_VIDEOS).document(videoId)
                .update(mapOf("published" to published, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudVideo(videoId: String): Result<Unit> {
        val path = "$COLLECTION_VIDEOS/$videoId"
        return try {
            requireUserId()
            db.collection(COLLECTION_VIDEOS).document(videoId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Admin Catalog: Novels & Chapters ---
    fun observeAdminNovels(): Flow<List<CloudNovel>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection(COLLECTION_NOVELS)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(CloudNovel::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, COLLECTION_NOVELS, uid)
                    throw error
                },
        )
    }

    fun observeChapters(novelId: String): Flow<List<CloudChapter>> = flow {
        val uid = requireUserId()
        val path = "$COLLECTION_NOVELS/$novelId/$SUBCOLLECTION_CHAPTERS"
        emitAll(
            db.collection(COLLECTION_NOVELS).document(novelId).collection(SUBCOLLECTION_CHAPTERS)
                .orderBy("number", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap -> snap.toObjects(CloudChapter::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                },
        )
    }

    suspend fun createCloudNovel(
        title: String,
        author: String,
        synopsis: String,
        coverUrl: String,
        genres: List<String>,
        year: Int,
        published: Boolean,
    ): Result<String> {
        val novelId = SecurityValidator.slugifyId(title)
        val path = "$COLLECTION_NOVELS/$novelId"
        return try {
            val uid = requireUserId()
            if (!adminMutationLimiter.allow()) {
                return Result.failure(IllegalStateException("Too many changes. Please wait a moment."))
            }
            val check = SecurityValidator.validateNovelUpload(title, author, synopsis, coverUrl, year, genres)
            if (!check.valid) return Result.failure(IllegalArgumentException(check.errorMessage ?: "Invalid novel"))

            val payload = buildMap<String, Any> {
                put("title", title.trim())
                put("author", author.trim())
                put("synopsis", synopsis.trim())
                if (coverUrl.isNotBlank()) put("coverUrl", coverUrl.trim())
                put("genres", genres.take(6))
                put("year", year.toLong())
                put("published", published)
                put("createdBy", uid)
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection(COLLECTION_NOVELS).document(novelId).set(payload).await()
            Result.success(novelId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudNovel(novelId: String): Result<Unit> {
        val path = "$COLLECTION_NOVELS/$novelId"
        return try {
            requireUserId()
            db.collection(COLLECTION_NOVELS).document(novelId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addNovelChapter(
        novelId: String,
        number: Int,
        title: String,
        body: String,
        estimatedMinutes: Int,
        published: Boolean,
    ): Result<String> {
        val chapterId = "ch_${number}_${System.currentTimeMillis() % 10000}"
        val path = "$COLLECTION_NOVELS/$novelId/$SUBCOLLECTION_CHAPTERS/$chapterId"
        return try {
            val uid = requireUserId()
            if (!adminMutationLimiter.allow()) {
                return Result.failure(IllegalStateException("Too many changes. Please wait a moment."))
            }
            val check = SecurityValidator.validateChapterUpload(number, title, body, estimatedMinutes)
            if (!check.valid) return Result.failure(IllegalArgumentException(check.errorMessage ?: "Invalid chapter"))

            val payload = mapOf(
                "novelId" to novelId,
                "number" to number.toLong(),
                "title" to title.trim(),
                "body" to body.trim(),
                "estimatedMinutes" to estimatedMinutes.toLong(),
                "published" to published,
                "createdBy" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            db.collection(COLLECTION_NOVELS).document(novelId)
                .collection(SUBCOLLECTION_CHAPTERS).document(chapterId)
                .set(payload).await()
            Result.success(chapterId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNovelChapter(novelId: String, chapterId: String): Result<Unit> {
        val path = "$COLLECTION_NOVELS/$novelId/$SUBCOLLECTION_CHAPTERS/$chapterId"
        return try {
            requireUserId()
            db.collection(COLLECTION_NOVELS).document(novelId)
                .collection(SUBCOLLECTION_CHAPTERS).document(chapterId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Analytics: views, buffering, errors ---
    suspend fun logAnalyticsEvent(
        movieId: String,
        movieTitle: String,
        eventType: String,
        detail: String,
        durationMs: Long = 0L,
    ): Result<Unit> {
        val user = auth.currentUser ?: return Result.success(Unit) // Guest viewers stay offline/local
        if (eventType !in setOf("view", "buffer", "error")) {
            return Result.failure(IllegalArgumentException("Invalid analytics event type"))
        }
        if (!analyticsLimiter.allow()) return Result.success(Unit) // Silently throttle telemetry bursts
        val docRef = db.collection(COLLECTION_ANALYTICS).document()
        return try {
            val payload = mapOf(
                "userId" to user.uid,
                "movieId" to movieId.take(128),
                "movieTitle" to movieTitle.take(140),
                "eventType" to eventType,
                "detail" to detail.take(240),
                "durationMs" to durationMs.coerceIn(0L, 86_400_000L),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeAnalyticsSummaries(): Flow<List<MovieAnalyticsSummary>> = flow {
        val uid = requireUserId()
        emitAll(
            db.collection(COLLECTION_ANALYTICS)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(200)
                .snapshots()
                .map { snap ->
                    val events = snap.toObjects(AnalyticsEventDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    events.groupBy { it.movieId }
                        .map { (movieId, group) ->
                            MovieAnalyticsSummary(
                                movieId = movieId,
                                movieTitle = group.firstOrNull()?.movieTitle ?: movieId,
                                views = group.count { it.eventType == "view" },
                                bufferCount = group.count { it.eventType == "buffer" },
                                totalBufferMs = group.filter { it.eventType == "buffer" }.sumOf { it.durationMs },
                                errorCount = group.count { it.eventType == "error" },
                            )
                        }
                        .sortedByDescending { it.views + it.errorCount }
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, COLLECTION_ANALYTICS, uid)
                    throw error
                },
        )
    }

    // --- Synced Watch Party (when signed in) ---
    fun observeWatchPartyRoom(roomCode: String): Flow<WatchPartyRoomDoc?> = flow {
        val uid = requireUserId()
        val path = "$COLLECTION_PARTIES/$roomCode"
        emitAll(
            db.collection(COLLECTION_PARTIES).document(roomCode)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(WatchPartyRoomDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                    throw error
                },
        )
    }

    fun observeWatchPartyMessages(roomCode: String): Flow<List<WatchPartyMessageDoc>> = flow {
        val uid = requireUserId()
        val path = "$COLLECTION_PARTIES/$roomCode/$SUBCOLLECTION_MESSAGES"
        emitAll(
            db.collection(COLLECTION_PARTIES).document(roomCode).collection(SUBCOLLECTION_MESSAGES)
                .whereEqualTo("roomCode", roomCode)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(100)
                .snapshots()
                .map { snap -> snap.toObjects(WatchPartyMessageDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                    throw error
                },
        )
    }

    suspend fun createOrSyncWatchPartyRoom(
        roomCode: String,
        movieId: String,
        movieTitle: String,
        positionMs: Long,
        playing: Boolean,
    ): Result<Unit> {
        val path = "$COLLECTION_PARTIES/$roomCode"
        return try {
            val uid = requireUserId()
            val ref = db.collection(COLLECTION_PARTIES).document(roomCode)
            val snap = ref.get().await()
            if (!snap.exists()) {
                ref.set(
                    mapOf(
                        "hostUid" to uid,
                        "movieId" to movieId.take(128),
                        "movieTitle" to movieTitle.take(140),
                        "positionMs" to positionMs.coerceIn(0L, 86_400_000L),
                        "playing" to playing,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else if (snap.getString("hostUid") == uid) {
                ref.update(
                    mapOf(
                        "movieId" to movieId.take(128),
                        "movieTitle" to movieTitle.take(140),
                        "positionMs" to positionMs.coerceIn(0L, 86_400_000L),
                        "playing" to playing,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun sendPartyMessage(roomCode: String, text: String): Result<Unit> {
        val path = "$COLLECTION_PARTIES/$roomCode/$SUBCOLLECTION_MESSAGES"
        return try {
            val user = auth.currentUser ?: return Result.failure(IllegalStateException("Sign in to sync chat"))
            if (!partyMessageLimiter.allow()) {
                return Result.failure(IllegalStateException("Please wait a moment before sending again."))
            }
            val displayName = user.displayName?.take(40)?.takeIf { it.isNotBlank() } ?: "Viewer"
            val docRef = db.collection(COLLECTION_PARTIES).document(roomCode)
                .collection(SUBCOLLECTION_MESSAGES).document()
            docRef.set(
                mapOf(
                    "roomCode" to roomCode,
                    "senderUid" to user.uid,
                    "senderName" to displayName,
                    "text" to text.take(240),
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    private fun handleFlowError(error: Throwable, op: OperationType, path: String, expectedUid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
    }
}
