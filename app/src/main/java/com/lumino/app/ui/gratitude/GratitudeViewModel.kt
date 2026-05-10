package com.lumino.app.ui.gratitude

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lumino.app.AppContainer
import com.lumino.app.data.repository.GratitudeRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class GratitudeViewModel(
    private val gratitudeRepository: GratitudeRepository,
) : ViewModel() {

    val uiState: StateFlow<GratitudeUiState> = gratitudeRepository.getAll()
        .map { entries ->
            val today = LocalDate.now().toString()
            GratitudeUiState(
                entries = entries,
                todayEntry = entries.firstOrNull { it.date == today },
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = GratitudeUiState(),
        )

    // One-shot event so the UI can show a save confirmation without
    // baking transient state into the persistent UiState.
    private val _savedEvent = Channel<Unit>(Channel.CONFLATED)
    val savedEvent = _savedEvent.receiveAsFlow()

    fun save(text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            gratitudeRepository.saveToday(trimmed)
            _savedEvent.send(Unit)
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                GratitudeViewModel(gratitudeRepository = container.gratitudeRepository)
            }
        }
    }
}
