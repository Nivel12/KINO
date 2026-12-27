package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        WatchlistEntity::class,
        WatchProgressEntity::class,
        ReadingProgressEntity::class,
        NovelBookmarkEntity::class,
        OfflineNovelEntity::class,
        MovieReactionEntity::class,
        TitleRequestEntity::class,
        DownloadedVideoEntity::class,
    ],
    version = 3,
    exportSchema = false,
)
abstract class KinoDatabase : RoomDatabase() {
    abstract fun kinoDao(): KinoDao

    companion object {
        @Volatile
        private var INSTANCE: KinoDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS reading_progress (
                        novelId TEXT NOT NULL PRIMARY KEY,
                        chapterIndex INTEGER NOT NULL,
                        scrollOffset INTEGER NOT NULL,
                        chapterCount INTEGER NOT NULL,
                        updatedAtMs INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS novel_bookmarks (
                        id TEXT NOT NULL PRIMARY KEY,
                        novelId TEXT NOT NULL,
                        chapterIndex INTEGER NOT NULL,
                        chapterTitle TEXT NOT NULL,
                        note TEXT NOT NULL,
                        createdAtMs INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS offline_novels (
                        novelId TEXT NOT NULL PRIMARY KEY,
                        savedAtMs INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS movie_reactions (
                        movieId TEXT NOT NULL PRIMARY KEY,
                        reactionCode INTEGER NOT NULL,
                        updatedAtMs INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS title_requests (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        mediaType TEXT NOT NULL,
                        note TEXT NOT NULL,
                        createdAtMs INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS downloaded_videos (
                        movieId TEXT NOT NULL PRIMARY KEY,
                        filePath TEXT NOT NULL,
                        sizeBytes INTEGER NOT NULL,
                        downloadedAtMs INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
            }
        }

        fun getInstance(context: Context): KinoDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KinoDatabase::class.java,
                    "kino_local.db",
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}


