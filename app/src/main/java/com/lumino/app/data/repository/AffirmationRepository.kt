package com.lumino.app.data.repository

import com.lumino.app.data.db.AffirmationDao
import com.lumino.app.data.db.AffirmationEntity
import kotlinx.coroutines.flow.Flow

class AffirmationRepository(private val dao: AffirmationDao) {

    fun getAll(): Flow<List<AffirmationEntity>> = dao.getAll()

    suspend fun insert(affirmation: AffirmationEntity) = dao.insert(affirmation)

    suspend fun delete(affirmation: AffirmationEntity) = dao.delete(affirmation)

    suspend fun getRandom(): AffirmationEntity? = dao.getRandom()

    suspend fun seedDefaultsIfEmpty() {
        if (dao.count() > 0) return
        DEFAULT_AFFIRMATIONS.forEach { text ->
            dao.insert(
                AffirmationEntity(
                    text = text,
                    createdAt = System.currentTimeMillis(),
                )
            )
        }
    }

    companion object {
        val DEFAULT_AFFIRMATIONS = listOf(
            "I am capable of handling what comes today.",
            "I choose where I focus my energy.",
            "I am enough as I am right now.",
        )
    }
}
