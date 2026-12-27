package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.Genre
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kinoDataStore: DataStore<Preferences> by preferencesDataStore(name = "kino_prefs")

data class PlaybackSettings(
    val autoplayNext: Boolean = true,
    val preferHighQuality: Boolean = true,
    val captionsEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val preferredGenres: Set<Genre> = emptySet(),
)

class PlaybackPreferences(private val context: Context) {
    private object Keys {
        val AUTOPLAY_NEXT = booleanPreferencesKey("autoplay_next")
        val PREFER_HIGH_QUALITY = booleanPreferencesKey("prefer_high_quality")
        val CAPTIONS_ENABLED = booleanPreferencesKey("captions_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val PREFERRED_GENRES = stringSetPreferencesKey("preferred_genres")
    }

    val settings: Flow<PlaybackSettings> = context.kinoDataStore.data.map { prefs ->
        val rawGenres = prefs[Keys.PREFERRED_GENRES].orEmpty()
        val parsedGenres = rawGenres.mapNotNull { name ->
            runCatching { Genre.valueOf(name) }.getOrNull()?.takeIf { it != Genre.ALL }
        }.toSet()

        PlaybackSettings(
            autoplayNext = prefs[Keys.AUTOPLAY_NEXT] ?: true,
            preferHighQuality = prefs[Keys.PREFER_HIGH_QUALITY] ?: true,
            captionsEnabled = prefs[Keys.CAPTIONS_ENABLED] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            preferredGenres = parsedGenres,
        )
    }

    suspend fun setAutoplayNext(enabled: Boolean) {
        context.kinoDataStore.edit { it[Keys.AUTOPLAY_NEXT] = enabled }
    }

    suspend fun setPreferHighQuality(enabled: Boolean) {
        context.kinoDataStore.edit { it[Keys.PREFER_HIGH_QUALITY] = enabled }
    }

    suspend fun setCaptionsEnabled(enabled: Boolean) {
        context.kinoDataStore.edit { it[Keys.CAPTIONS_ENABLED] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.kinoDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun togglePreferredGenre(genre: Genre) {
        if (genre == Genre.ALL) return
        context.kinoDataStore.edit { prefs ->
            val current = prefs[Keys.PREFERRED_GENRES].orEmpty().toMutableSet()
            if (!current.add(genre.name)) {
                current.remove(genre.name)
            }
            prefs[Keys.PREFERRED_GENRES] = current
        }
    }

    suspend fun setPreferredGenres(genres: Set<Genre>) {
        context.kinoDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_GENRES] = genres
                .filter { it != Genre.ALL }
                .map { it.name }
                .toSet()
        }
    }
}
