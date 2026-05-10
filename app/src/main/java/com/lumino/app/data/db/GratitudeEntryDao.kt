package com.lumino.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GratitudeEntryDao {

    @Query("SELECT * FROM gratitude_entries WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): GratitudeEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: GratitudeEntryEntity)

    @Query("SELECT * FROM gratitude_entries ORDER BY date DESC")
    fun getAll(): Flow<List<GratitudeEntryEntity>>

    // Returns all logged dates newest-first; streak is computed in Kotlin
    // because SQLite on API 26 (3.22) lacks the window functions needed
    // to express a consecutive-day streak in a single query.
    @Query("SELECT DISTINCT date FROM gratitude_entries ORDER BY date DESC")
    suspend fun getAllDatesSortedDesc(): List<String>
}
