package com.lumino.app.ui.gratitude

import com.lumino.app.data.db.GratitudeEntryEntity

data class GratitudeUiState(
    val entries: List<GratitudeEntryEntity> = emptyList(),
    val todayEntry: GratitudeEntryEntity? = null,
)
