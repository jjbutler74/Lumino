package com.lumino.app.data.repository

import com.lumino.app.data.db.GratitudeEntryDao
import com.lumino.app.data.db.GratitudeEntryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class GratitudeRepository(private val dao: GratitudeEntryDao) {

    fun getAll(): Flow<List<GratitudeEntryEntity>> = dao.getAll()

    suspend fun getByDate(date: String): GratitudeEntryEntity? = dao.getByDate(date)

    suspend fun insert(entry: GratitudeEntryEntity) = dao.insert(entry)

    // Inserts today's entry or replaces it if one already exists.
    // Uses the existing PK so OnConflictStrategy.REPLACE updates in place.
    suspend fun saveToday(text: String) {
        val today = LocalDate.now().toString()
        val existing = dao.getByDate(today)
        dao.insert(
            existing?.copy(text = text)
                ?: GratitudeEntryEntity(text = text, date = today, createdAt = System.currentTimeMillis())
        )
    }

    // Reactive — emits whenever the gratitude table changes.
    val todayLoggedFlow: Flow<Boolean> = dao.getAll().map { entries ->
        val today = LocalDate.now().toString() // yyyy-MM-dd
        entries.any { it.date == today }
    }

    // Reactive streak for the home screen.
    val streakFlow: Flow<Int> = dao.getAll().map { entries ->
        computeStreak(entries.map { LocalDate.parse(it.date) }.toSet())
    }

    // One-shot version kept for callers that don't need a live stream.
    suspend fun getStreak(): Int =
        computeStreak(dao.getAllDatesSortedDesc().map { LocalDate.parse(it) }.toSet())

    private fun computeStreak(dates: Set<LocalDate>): Int {
        if (dates.isEmpty()) return 0
        var streak = 0
        var day = LocalDate.now()
        // Don't penalise the user for not yet logging today — start from yesterday
        // if today has no entry, so mid-day doesn't break the streak.
        if (day !in dates) day = day.minusDays(1)
        while (day in dates) {
            streak++
            day = day.minusDays(1)
        }
        return streak
    }
}
