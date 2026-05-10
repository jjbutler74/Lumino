package com.lumino.app.ui.settings

import com.lumino.app.data.repository.SettingsRepository

data class SettingsUiState(
    val affirmationTimes: Set<String> = SettingsRepository.DEFAULT_AFFIRMATION_TIMES,
    val gratitudeTime: String = SettingsRepository.DEFAULT_GRATITUDE_TIME,
)
