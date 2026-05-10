package com.lumino.app.ui.affirmations

import com.lumino.app.data.db.AffirmationEntity

data class AffirmationsUiState(
    val affirmations: List<AffirmationEntity> = emptyList(),
)
