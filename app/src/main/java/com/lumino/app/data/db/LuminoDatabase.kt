package com.lumino.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [AffirmationEntity::class, GratitudeEntryEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class LuminoDatabase : RoomDatabase() {

    abstract fun affirmationDao(): AffirmationDao
    abstract fun gratitudeEntryDao(): GratitudeEntryDao

    companion object {
        @Volatile
        private var instance: LuminoDatabase? = null

        fun getInstance(context: Context): LuminoDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LuminoDatabase::class.java,
                    "lumino.db",
                ).build().also { instance = it }
            }
    }
}
