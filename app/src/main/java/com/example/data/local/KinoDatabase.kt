package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [WatchlistEntity::class, WatchProgressEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class KinoDatabase : RoomDatabase() {
    abstract fun kinoDao(): KinoDao

    companion object {
        @Volatile
        private var INSTANCE: KinoDatabase? = null

        fun getInstance(context: Context): KinoDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    KinoDatabase::class.java,
                    "kino_local.db",
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
    }
}
