package com.lumino.app.ui.home

data class HomeUiState(
    val date: String = "",
    val affirmationsSeen: Int = 0,
    val gratitudeLogged: Boolean = false,
    val streak: Int = 0,
)
