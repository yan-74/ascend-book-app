package com.example.bookreadingapp.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import androidx.compose.material3.Text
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
import java.lang.Thread.State
import java.util.Locale

@HiltViewModel
class TTSViewModel @Inject constructor(
    private val repository: ITTSRepository,
    @ApplicationContext private val appContext: Context
) : ViewModel(), TextToSpeech.OnInitListener{

    private val _chapterText = MutableStateFlow("")
    val chapterText: StateFlow<String> = _chapterText

    private val _ttsState = MutableStateFlow<TTSState>(TTSState.Preparing)
    val ttsState: StateFlow<TTSState> = _ttsState

    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(appContext, this)
    }

    fun loadChapter(chapterId: Int){
        viewModelScope.launch(Dispatchers.IO) {
            val text = repository.loadChapterText(chapterId)
            Log.d("TTS", "Loaded chapter text: ${text.take(50)}, ${chapterId}, STATE: ${_ttsState.value}")
            _chapterText.value = text
        }
    }

    override fun onInit(status: Int) {
        Log.d("TTS", "onInit called with status: $status")
        isReady = status == TextToSpeech.SUCCESS
        Log.d("TTS", "isReady = $isReady")
        if(!isReady){
            _ttsState.value = TTSState.Error("TTS initialization failed")
            return
        }

        tts!!.setLanguage(Locale.US)
        //TRACK PROGRESS HERE
    }

    fun speak(){
        val text = _chapterText.value
        Log.d("TTS", "Attempting to speak: ${text}")
        if (!isReady){
            Log.d("TTS", "TTS not ready yet, queuing text")
            return
        }
        if (text.isNotBlank()) {
            _ttsState.value = TTSState.Playing
            Log.d("TTS", "STATE: ${_ttsState.value}")
            val maxLength = 4000 // safe chunk size
            var start = 0
            while (start < text.length) {
                val end = (start + maxLength).coerceAtMost(text.length)
                val chunk = text.substring(start, end)
                tts?.speak(chunk, TextToSpeech.QUEUE_ADD, null, "chunk_$start")
                start = end
            }
        } else{
            Log.d("TTS", "Text is blank, not speaking")
        }
    }

    fun pause(){
        if(_ttsState.value != TTSState.Playing){
            return
        }
        tts?.stop()
        _ttsState.value = TTSState.Paused
    }

    fun resume(){
        if (_ttsState.value != TTSState.Paused){
            return
        }

        // RESUME LOGIC
        _ttsState.value = TTSState.Playing
    }

    fun stop(){
        tts?.stop()
        _ttsState.value = TTSState.Stopped
    }

    override fun onCleared() {
        tts!!.shutdown()
    }
}