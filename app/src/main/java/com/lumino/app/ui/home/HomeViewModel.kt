package com.lumino.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lumino.app.AppContainer
import com.lumino.app.data.repository.AffirmationRepository
import com.lumino.app.data.repository.GratitudeRepository
import com.lumino.app.data.repository.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class HomeViewModel(
    private val affirmationRepository: AffirmationRepository,
    private val gratitudeRepository: GratitudeRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        settingsRepository.affirmationTimesFlow,
        gratitudeRepository.todayLoggedFlow,
        gratitudeRepository.streakFlow,
    ) { times, logged, streak ->
        HomeUiState(
            date = LocalDate.now().format(DATE_FORMATTER),
            affirmationsSeen = countPassedTimes(times),
            gratitudeLogged = logged,
            streak = streak,
        )
    }.stateIn(
        scope = viewModelScope,
        // Keep upstream flows alive for 5s after the last collector drops (e.g. rotation),
        // so the DB isn't queried again on a quick config change.
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    // Counts how many of today's scheduled affirmation times have already passed.
    // This is a proxy for "seen" — no delivery log needed, and it's always correct
    // to within the granularity of when the user opens the app.
    private fun countPassedTimes(times: Set<String>): Int {
        val now = LocalTime.now()
        return times.count { time ->
            val (h, m) = time.split(":").map { it.toInt() }
            LocalTime.of(h, m).isBefore(now)
        }
    }

    companion object {
        private val DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, MMMM d")

        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    affirmationRepository = container.affirmationRepository,
                    gratitudeRepository = container.gratitudeRepository,
                    settingsRepository = container.settingsRepository,
                )
            }
        }
    }
}
