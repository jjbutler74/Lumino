package com.lumino.app.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.MutableCreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lumino.app.AppContainer
import com.lumino.app.data.repository.SettingsRepository
import com.lumino.app.workers.NotificationScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY

class SettingsViewModel(
    application: Application,
    private val settingsRepository: SettingsRepository,
) : AndroidViewModel(application) {

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.affirmationTimesFlow,
        settingsRepository.gratitudeTimeFlow,
    ) { times, gratitudeTime ->
        SettingsUiState(affirmationTimes = times, gratitudeTime = gratitudeTime)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun setAffirmationTimes(times: Set<String>) {
        viewModelScope.launch {
            settingsRepository.setAffirmationTimes(times)
            // Re-read gratitude time from state rather than the flow to avoid
            // a suspended first() call racing with the settings write above.
            NotificationScheduler.scheduleAll(
                context = getApplication(),
                affirmationTimes = times,
                gratitudeTime = uiState.value.gratitudeTime,
            )
        }
    }

    fun setGratitudeTime(time: String) {
        viewModelScope.launch {
            settingsRepository.setGratitudeTime(time)
            NotificationScheduler.scheduleAll(
                context = getApplication(),
                affirmationTimes = uiState.value.affirmationTimes,
                gratitudeTime = time,
            )
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                SettingsViewModel(
                    application = this[APPLICATION_KEY]!!,
                    settingsRepository = container.settingsRepository,
                )
            }
        }
    }
}
