package com.example.bookreadingapp.ui

sealed class TTSState {
    data object Idle : TTSState()
    data object Preparing : TTSState()
    data object Playing : TTSState()
    data object Paused : TTSState()
    data object Stopped : TTSState()
    data class Error (val message: String): TTSState()
}