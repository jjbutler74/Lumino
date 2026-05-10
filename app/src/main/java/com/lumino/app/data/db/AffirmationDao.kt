package com.lumino.app.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AffirmationDao {

    @Query("SELECT * FROM affirmations ORDER BY createdAt DESC")
    fun getAll(): Flow<List<AffirmationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(affirmation: AffirmationEntity)

    @Delete
    suspend fun delete(affirmation: AffirmationEntity)

    @Query("SELECT * FROM affirmations ORDER BY RANDOM() LIMIT 1")
    suspend fun getRandom(): AffirmationEntity?

    @Query("SELECT COUNT(*) FROM affirmations")
    suspend fun count(): Int
}
