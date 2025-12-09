package com.example.bookreadingapp.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.data.repository.ITTSRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale

@HiltViewModel
class TTSViewModel @Inject constructor(
    private val repository: ITTSRepository,
) : ViewModel(){

    val ttsState: StateFlow<TTSState> = repository.ttsState
    val chapterText: StateFlow<String> = repository.chapterText

    fun loadChapter(id: Int){
        viewModelScope.launch {
            repository.loadChapter(id)
        }
    }

    fun speak() = repository.speak()
    fun pause() = repository.pause()
    fun resume() = repository.resume()
    fun stop() = repository.stop()
}