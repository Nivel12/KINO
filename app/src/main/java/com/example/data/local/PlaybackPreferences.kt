package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.Genre
import com.example.data.model.ReaderTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.kinoDataStore: DataStore<Preferences> by preferencesDataStore(name = "kino_prefs")

private const val RECENT_SEARCH_DELIMITER = "\n"
private const val MAX_RECENT_SEARCHES = 6

data class PlaybackSettings(
    val autoplayNext: Boolean = true,
    val preferHighQuality: Boolean = true,
    val dataSaverEnabled: Boolean = false,
    val captionsEnabled: Boolean = false,
    val hapticsEnabled: Boolean = true,
    val preferredGenres: Set<Genre> = emptySet(),
    val recentSearches: List<String> = emptyList(),
    val readerFontSizeSp: Float = 18f,
    val readerTheme: ReaderTheme = ReaderTheme.DARK,
    val ttsSpeechRate: Float = 1.0f,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM,
    val newReleaseNotificationsEnabled: Boolean = false,
)

class PlaybackPreferences(private val context: Context) {
    private object Keys {
        val AUTOPLAY_NEXT = booleanPreferencesKey("autoplay_next")
        val PREFER_HIGH_QUALITY = booleanPreferencesKey("prefer_high_quality")
        val DATA_SAVER_ENABLED = booleanPreferencesKey("data_saver_enabled")
        val CAPTIONS_ENABLED = booleanPreferencesKey("captions_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val PREFERRED_GENRES = stringSetPreferencesKey("preferred_genres")
        val RECENT_SEARCHES = stringPreferencesKey("recent_searches")
        val READER_FONT_SIZE = floatPreferencesKey("reader_font_size")
        val READER_THEME = stringPreferencesKey("reader_theme")
        val TTS_SPEECH_RATE = floatPreferencesKey("tts_speech_rate")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val NEW_RELEASE_NOTIFICATIONS = booleanPreferencesKey("new_release_notifications")
    }

    val settings: Flow<PlaybackSettings> = context.kinoDataStore.data.map { prefs ->
        val rawGenres = prefs[Keys.PREFERRED_GENRES].orEmpty()
        val parsedGenres = rawGenres.mapNotNull { name ->
            runCatching { Genre.valueOf(name) }.getOrNull()?.takeIf { it != Genre.ALL }
        }.toSet()

        val rawRecent = prefs[Keys.RECENT_SEARCHES].orEmpty()
        val recent = rawRecent
            .split(RECENT_SEARCH_DELIMITER)
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .take(MAX_RECENT_SEARCHES)

        val theme = prefs[Keys.READER_THEME]?.let { name ->
            runCatching { ReaderTheme.valueOf(name) }.getOrNull()
        } ?: ReaderTheme.DARK

        val language = prefs[Keys.APP_LANGUAGE]?.let { name ->
            runCatching { AppLanguage.valueOf(name) }.getOrNull()
        } ?: AppLanguage.SYSTEM

        PlaybackSettings(
            autoplayNext = prefs[Keys.AUTOPLAY_NEXT] ?: true,
            preferHighQuality = prefs[Keys.PREFER_HIGH_QUALITY] ?: true,
            dataSaverEnabled = prefs[Keys.DATA_SAVER_ENABLED] ?: false,
            captionsEnabled = prefs[Keys.CAPTIONS_ENABLED] ?: false,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            preferredGenres = parsedGenres,
            recentSearches = recent,
            readerFontSizeSp = (prefs[Keys.READER_FONT_SIZE] ?: 18f).coerceIn(14f, 28f),
            readerTheme = theme,
            ttsSpeechRate = (prefs[Keys.TTS_SPEECH_RATE] ?: 1.0f).coerceIn(0.75f, 1.75f),
            appLanguage = language,
            newReleaseNotificationsEnabled = prefs[Keys.NEW_RELEASE_NOTIFICATIONS] ?: false,
        )
    }

    suspend fun setAutoplayNext(enabled: Boolean) {
        context.kinoDataStore.edit { it[Keys.AUTOPLAY_NEXT] = enabled }
    }

    suspend fun setPreferHighQuality(enabled: Boolean) {
        context.kinoDataStore.edit {
            it[Keys.PREFER_HIGH_QUALITY] = enabled
            if (enabled) it[Keys.DATA_SAVER_ENABLED] = false
        }
    }

    suspend fun setDataSaverEnabled(enabled: Boolean) {
        context.kinoDataStore.edit {
            it[Keys.DATA_SAVER_ENABLED] = enabled
            if (enabled) it[Keys.PREFER_HIGH_QUALITY] = false
        }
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

    suspend fun addRecentSearch(query: String) {
        val clean = query.trim().replace(RECENT_SEARCH_DELIMITER, " ")
        if (clean.length < 2) return
        context.kinoDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_SEARCHES]
                .orEmpty()
                .split(RECENT_SEARCH_DELIMITER)
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.equals(clean, ignoreCase = true) }
            val updated = (listOf(clean) + current).take(MAX_RECENT_SEARCHES)
            prefs[Keys.RECENT_SEARCHES] = updated.joinToString(RECENT_SEARCH_DELIMITER)
        }
    }

    suspend fun removeRecentSearch(query: String) {
        context.kinoDataStore.edit { prefs ->
            val updated = prefs[Keys.RECENT_SEARCHES]
                .orEmpty()
                .split(RECENT_SEARCH_DELIMITER)
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.equals(query.trim(), ignoreCase = true) }
            prefs[Keys.RECENT_SEARCHES] = updated.joinToString(RECENT_SEARCH_DELIMITER)
        }
    }

    suspend fun clearRecentSearches() {
        context.kinoDataStore.edit { it.remove(Keys.RECENT_SEARCHES) }
    }

    suspend fun setReaderFontSize(sizeSp: Float) {
        context.kinoDataStore.edit { it[Keys.READER_FONT_SIZE] = sizeSp.coerceIn(14f, 28f) }
    }

    suspend fun setReaderTheme(theme: ReaderTheme) {
        context.kinoDataStore.edit { it[Keys.READER_THEME] = theme.name }
    }

    suspend fun setTtsSpeechRate(rate: Float) {
        context.kinoDataStore.edit { it[Keys.TTS_SPEECH_RATE] = rate.coerceIn(0.75f, 1.75f) }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.kinoDataStore.edit { it[Keys.APP_LANGUAGE] = language.name }
    }

    suspend fun setNewReleaseNotificationsEnabled(enabled: Boolean) {
        context.kinoDataStore.edit { it[Keys.NEW_RELEASE_NOTIFICATIONS] = enabled }
    }
}


