package com.example.data.model

import androidx.compose.runtime.Immutable
import kotlin.math.roundToInt

@Immutable
data class RecommendedMovie(
    val movie: Movie,
    val score: Double,
    val matchPercent: Int,
    val reason: String,
    val matchedGenres: List<Genre> = emptyList(),
    val sourceMovieTitle: String? = null,
)

@Immutable
data class TasteProfile(
    val preferredGenres: Set<Genre>,
    val watchedCount: Int,
    val savedCount: Int,
    val topGenres: List<Genre>,
)

object RecommendationEngine {

    private data class ScoredCandidate(
        val movie: Movie,
        val rawScore: Double,
        val matchedPreferred: List<Genre>,
        val matchedWatchedGenres: List<Genre>,
        val matchedSavedGenres: List<Genre>,
        val bestSourceMovie: Movie?,
        val bestSourceContribution: Double,
        val matchedDirectorFrom: Movie?,
        val isCompleted: Boolean,
    )

    fun recommend(
        catalog: List<Movie>,
        preferredGenres: Set<Genre>,
        progressList: List<WatchProgress>,
        watchlistIds: Set<String>,
        limit: Int = 6,
        reactionsByMovieId: Map<String, MovieReaction> = emptyMap(),
    ): List<RecommendedMovie> {
        val activePreferred = preferredGenres.filter { it != Genre.ALL }.toSet()
        val movieById = catalog.associateBy { it.id }

        val progressById = progressList.associateBy { it.movieId }
        val watchedHistory = progressList
            .filter { it.positionMs > 1_000L || it.isCompleted }
            .sortedByDescending { it.updatedAtMs }
            .mapNotNull { progress ->
                movieById[progress.movieId]?.let { movie -> movie to progress }
            }

        val savedMovies = watchlistIds.mapNotNull { movieById[it] }
        val likedIds = reactionsByMovieId.filterValues { it == MovieReaction.LIKE }.keys
        val dislikedIds = reactionsByMovieId.filterValues { it == MovieReaction.DISLIKE }.keys
        val completedIds = watchedHistory.filter { it.second.isCompleted }.map { it.first.id }.toSet()
        val isColdStart = activePreferred.isEmpty() && watchedHistory.isEmpty() &&
            savedMovies.isEmpty() && likedIds.isEmpty() && dislikedIds.isEmpty()

        // Cold-start fallback: highest-rated curated films
        if (isColdStart) {
            return catalog
                .sortedByDescending { it.rating * 10 + if (it.isOpenCinemaOriginal) 2 else 0 }
                .take(limit)
                .mapIndexed { idx, movie ->
                    val pct = (92 - idx * 3).coerceIn(72, 95)
                    RecommendedMovie(
                        movie = movie,
                        score = movie.rating,
                        matchPercent = pct,
                        reason = if (movie.isOpenCinemaOriginal) "Acclaimed spotlight pick" else "Popular with viewers",
                        matchedGenres = movie.genres.take(2),
                    )
                }
        }

        // Accumulate genre, director, and studio affinity weights
        val watchedGenreAffinity = mutableMapOf<Genre, Double>()
        val savedGenreAffinity = mutableMapOf<Genre, Double>()
        val directorAffinity = mutableMapOf<String, Pair<Double, Movie>>()
        val studioAffinity = mutableMapOf<String, Double>()

        watchedHistory.forEachIndexed { recencyIndex, (watched, progress) ->
            val recencyMultiplier = (1.0 - recencyIndex * 0.12).coerceAtLeast(0.45)
            val completionWeight = when {
                progress.isCompleted -> 1.0
                progress.fraction >= 0.4f -> 0.78
                progress.fraction >= 0.1f -> 0.52
                else -> 0.35
            }
            val weight = completionWeight * recencyMultiplier
            watched.genres.forEach { genre ->
                if (genre != Genre.ALL) {
                    watchedGenreAffinity[genre] = (watchedGenreAffinity[genre] ?: 0.0) + (2.4 * weight)
                }
            }
            val existingDir = directorAffinity[watched.director]
            val dirBoost = 1.6 * weight
            if (existingDir == null || dirBoost > existingDir.first) {
                directorAffinity[watched.director] = ((existingDir?.first ?: 0.0) + dirBoost) to watched
            }
            studioAffinity[watched.studio] = (studioAffinity[watched.studio] ?: 0.0) + (0.75 * weight)
        }

        savedMovies.forEach { saved ->
            saved.genres.forEach { genre ->
                if (genre != Genre.ALL) {
                    savedGenreAffinity[genre] = (savedGenreAffinity[genre] ?: 0.0) + 1.35
                }
            }
            studioAffinity[saved.studio] = (studioAffinity[saved.studio] ?: 0.0) + 0.3
        }

        // Thumbs up boosts affinity; thumbs down lowers affinity
        likedIds.mapNotNull { movieById[it] }.forEach { liked ->
            liked.genres.forEach { genre ->
                if (genre != Genre.ALL) {
                    savedGenreAffinity[genre] = (savedGenreAffinity[genre] ?: 0.0) + 2.2
                }
            }
            val existingDir = directorAffinity[liked.director]
            directorAffinity[liked.director] = ((existingDir?.first ?: 0.0) + 1.5) to liked
        }
        val dislikedGenrePenalty = mutableMapOf<Genre, Double>()
        dislikedIds.mapNotNull { movieById[it] }.forEach { disliked ->
            disliked.genres.forEach { genre ->
                if (genre != Genre.ALL) {
                    dislikedGenrePenalty[genre] = (dislikedGenrePenalty[genre] ?: 0.0) + 1.2
                }
            }
        }

        val candidates = catalog.mapNotNull { movie ->
            val isCompleted = movie.id in completedIds
            val inProgress = progressById[movie.id]?.let { !it.isCompleted && it.positionMs > 1_000L } == true

            // Skip actively mid-way films (they live in Continue Watching) and explicitly disliked films
            if (inProgress || movie.id in dislikedIds) return@mapNotNull null

            val matchedPreferred = movie.genres.filter { it in activePreferred }
            val matchedWatchedGenres = movie.genres.filter { (watchedGenreAffinity[it] ?: 0.0) > 0.0 }
            val matchedSavedGenres = movie.genres.filter { (savedGenreAffinity[it] ?: 0.0) > 0.0 }

            var score = 0.0
            score += matchedPreferred.size * 3.1
            // Bonus if all of a user's preferred genres match or strong overlap
            if (activePreferred.isNotEmpty() && matchedPreferred.size >= 2) {
                score += 1.2
            }

            movie.genres.forEach { genre ->
                score += watchedGenreAffinity[genre] ?: 0.0
                score += savedGenreAffinity[genre] ?: 0.0
                score -= dislikedGenrePenalty[genre] ?: 0.0
            }

            val dirEntry = directorAffinity[movie.director]
            val matchedDirectorFrom = if (dirEntry != null && dirEntry.second.id != movie.id) {
                score += dirEntry.first
                dirEntry.second
            } else {
                null
            }

            if (movie.id !in progressById) {
                score += (studioAffinity[movie.studio] ?: 0.0) * 0.7
            }

            // Quality prior breaks ties in favor of stronger cinema
            score += movie.rating * 0.32
            if (movie.isOpenCinemaOriginal) score += 0.45

            // Determine single best source film from watch history for explainability
            var bestSource: Movie? = null
            var bestOverlapScore = 0.0
            watchedHistory.forEachIndexed { recencyIndex, (watched, progress) ->
                if (watched.id == movie.id) return@forEachIndexed
                val shared = watched.genres.count { it in movie.genres }
                val dirMatch = if (watched.director == movie.director) 2.0 else 0.0
                val overlap = (shared * 1.5 + dirMatch) * (0.65 + progress.fraction * 0.35) *
                    (1.0 - recencyIndex * 0.1).coerceAtLeast(0.5)
                if (overlap > bestOverlapScore) {
                    bestOverlapScore = overlap
                    bestSource = watched
                }
            }

            // Slightly penalize already-completed films so unseen titles stay front and center
            val adjustedScore = if (isCompleted) score * 0.25 else score

            ScoredCandidate(
                movie = movie,
                rawScore = adjustedScore,
                matchedPreferred = matchedPreferred,
                matchedWatchedGenres = matchedWatchedGenres,
                matchedSavedGenres = matchedSavedGenres,
                bestSourceMovie = bestSource,
                bestSourceContribution = bestOverlapScore,
                matchedDirectorFrom = matchedDirectorFrom,
                isCompleted = isCompleted,
            )
        }

        val sorted = candidates.sortedWith(
            compareBy<ScoredCandidate> { it.isCompleted }
                .thenByDescending { it.rawScore }
                .thenByDescending { it.movie.rating },
        )

        val unseenMax = sorted.firstOrNull { !it.isCompleted }?.rawScore
            ?: sorted.firstOrNull()?.rawScore
            ?: 1.0

        return sorted.take(limit).mapIndexed { index, candidate ->
            val ratio = if (unseenMax > 0.0) (candidate.rawScore / unseenMax).coerceIn(0.0, 1.0) else 0.5
            val matchPercent = when {
                candidate.isCompleted -> (68 + (ratio * 14).roundToInt()).coerceIn(62, 82)
                else -> (72 + (ratio * 26).roundToInt() - if (index == 0) 0 else 1).coerceIn(70, 98)
            }

            val reason = buildReason(candidate)
            val displayGenres = (candidate.matchedPreferred + candidate.matchedWatchedGenres + candidate.matchedSavedGenres)
                .distinct()
                .ifEmpty { candidate.movie.genres.take(2) }

            RecommendedMovie(
                movie = candidate.movie,
                score = candidate.rawScore,
                matchPercent = matchPercent,
                reason = reason,
                matchedGenres = displayGenres,
                sourceMovieTitle = candidate.bestSourceMovie?.title,
            )
        }
    }

    fun relatedForMovie(
        target: Movie,
        catalog: List<Movie>,
        preferredGenres: Set<Genre>,
        limit: Int = 6,
    ): List<Movie> {
        val activePreferred = preferredGenres.filter { it != Genre.ALL }.toSet()
        return catalog
            .filter { it.id != target.id }
            .sortedByDescending { other ->
                val sharedGenres = other.genres.count { it in target.genres } * 3.0
                val sameDirector = if (other.director == target.director) 2.5 else 0.0
                val sameStudio = if (other.studio == target.studio) 1.0 else 0.0
                val preferredBoost = other.genres.count { it in activePreferred } * 1.1
                val originalBoost = if (other.isOpenCinemaOriginal) 0.5 else 0.0
                sharedGenres + sameDirector + sameStudio + preferredBoost + originalBoost + other.rating * 0.15
            }
            .take(limit)
    }

    fun buildTasteProfile(
        catalog: List<Movie>,
        preferredGenres: Set<Genre>,
        progressList: List<WatchProgress>,
        watchlistIds: Set<String>,
    ): TasteProfile {
        val activePreferred = preferredGenres.filter { it != Genre.ALL }.toSet()
        val movieById = catalog.associateBy { it.id }
        val watched = progressList.filter { it.positionMs > 1_000L || it.isCompleted }

        val genreScores = mutableMapOf<Genre, Double>()
        activePreferred.forEach { genreScores[it] = (genreScores[it] ?: 0.0) + 3.0 }
        watched.forEach { progress ->
            movieById[progress.movieId]?.genres?.forEach { genre ->
                if (genre != Genre.ALL) {
                    genreScores[genre] = (genreScores[genre] ?: 0.0) + (1.0 + progress.fraction)
                }
            }
        }
        watchlistIds.forEach { id ->
            movieById[id]?.genres?.forEach { genre ->
                if (genre != Genre.ALL) {
                    genreScores[genre] = (genreScores[genre] ?: 0.0) + 0.8
                }
            }
        }

        val topGenres = genreScores.entries
            .sortedByDescending { it.value }
            .take(3)
            .map { it.key }

        return TasteProfile(
            preferredGenres = activePreferred,
            watchedCount = watched.size,
            savedCount = watchlistIds.size,
            topGenres = topGenres,
        )
    }

    private fun buildReason(candidate: ScoredCandidate): String {
        if (candidate.isCompleted) {
            return "Watch again • Top match"
        }
        if (candidate.matchedDirectorFrom != null) {
            return "Same director as ${candidate.matchedDirectorFrom.title}"
        }
        val bestSource = candidate.bestSourceMovie
        if (bestSource != null && candidate.bestSourceContribution >= 1.2) {
            return if (candidate.matchedPreferred.isNotEmpty()) {
                "Because you watched ${bestSource.title} • ${candidate.matchedPreferred.first().label}"
            } else {
                "Because you watched ${bestSource.title}"
            }
        }
        if (candidate.matchedPreferred.size >= 2) {
            return "Matches ${candidate.matchedPreferred[0].label} & ${candidate.matchedPreferred[1].label}"
        }
        if (candidate.matchedPreferred.size == 1) {
            return "Because you like ${candidate.matchedPreferred.first().label}"
        }
        if (candidate.matchedSavedGenres.isNotEmpty()) {
            return "Similar to your My List"
        }
        if (candidate.matchedWatchedGenres.isNotEmpty()) {
            return "More ${candidate.matchedWatchedGenres.first().label} for you"
        }
        return "Highly rated in the vault"
    }
}
