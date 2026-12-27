package com.example.data.repository

import com.example.data.local.KinoDao
import com.example.data.local.PlaybackPreferences
import com.example.data.local.PlaybackSettings
import com.example.data.local.WatchProgressEntity
import com.example.data.local.WatchlistEntity
import com.example.data.model.Movie
import com.example.data.model.MovieCatalog
import com.example.data.model.WatchProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class KinoRepository(
    private val dao: KinoDao,
    private val preferences: PlaybackPreferences,
) {
    val catalog: List<Movie> = MovieCatalog.films
    val spotlight: Movie = MovieCatalog.spotlight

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

    val playbackSettings: Flow<PlaybackSettings> = preferences.settings

    fun findMovie(id: String): Movie? = MovieCatalog.byId(id)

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
            )
        )
    }

    suspend fun removeProgress(movieId: String) {
        dao.deleteProgress(movieId)
    }

    suspend fun clearAllProgress() {
        dao.clearAllProgress()
    }

    suspend fun setAutoplayNext(enabled: Boolean) = preferences.setAutoplayNext(enabled)
    suspend fun setPreferHighQuality(enabled: Boolean) = preferences.setPreferHighQuality(enabled)
    suspend fun setCaptionsEnabled(enabled: Boolean) = preferences.setCaptionsEnabled(enabled)
    suspend fun setHapticsEnabled(enabled: Boolean) = preferences.setHapticsEnabled(enabled)
    suspend fun togglePreferredGenre(genre: com.example.data.model.Genre) = preferences.togglePreferredGenre(genre)
    suspend fun setPreferredGenres(genres: Set<com.example.data.model.Genre>) = preferences.setPreferredGenres(genres)
}
