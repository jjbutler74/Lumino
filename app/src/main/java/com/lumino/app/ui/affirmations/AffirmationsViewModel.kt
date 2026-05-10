package com.lumino.app.ui.affirmations

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.lumino.app.AppContainer
import com.lumino.app.data.db.AffirmationEntity
import com.lumino.app.data.repository.AffirmationRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AffirmationsViewModel(
    private val affirmationRepository: AffirmationRepository,
) : ViewModel() {

    val uiState: StateFlow<AffirmationsUiState> = affirmationRepository.getAll()
        .map { AffirmationsUiState(affirmations = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AffirmationsUiState(),
        )

    fun add(text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            affirmationRepository.insert(
                AffirmationEntity(text = trimmed, createdAt = System.currentTimeMillis())
            )
        }
    }

    fun delete(affirmation: AffirmationEntity) {
        viewModelScope.launch {
            affirmationRepository.delete(affirmation)
        }
    }

    companion object {
        fun factory(container: AppContainer): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AffirmationsViewModel(affirmationRepository = container.affirmationRepository)
            }
        }
    }
}
