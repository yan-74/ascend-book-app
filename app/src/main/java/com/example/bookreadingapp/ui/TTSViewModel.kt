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
import java.util.Locale

@HiltViewModel
class TTSViewModel @Inject constructor(
    private val repository: ITTSRepository,
    @ApplicationContext private val appContext: Context
) : ViewModel(), TextToSpeech.OnInitListener{
    private val _chapterText = MutableStateFlow("")
    val chapterText: StateFlow<String> = _chapterText

    private var tts: TextToSpeech? = null
    private var isReady = false

    init {
        tts = TextToSpeech(appContext, this)
    }

    fun loadChapter(chapterId: Int){
        viewModelScope.launch(Dispatchers.IO) {
            val text = repository.loadChapterText(chapterId)
            Log.d("TTS", "Loaded chapter text: ${text.take(50)}, ${chapterId}")
            _chapterText.value = text
        }
    }

    override fun onInit(status: Int) {
        Log.d("TTS", "onInit called with status: $status")
        isReady = status == TextToSpeech.SUCCESS
        Log.d("TTS", "isReady = $isReady")
        tts!!.setLanguage(Locale.US)

    }

    fun speak(){
        val text = _chapterText.value
        Log.d("TTS", "Attempting to speak: ${text}")
        if (!isReady){
            Log.d("TTS", "TTS not ready yet, queuing text")
            return
        }
        if (text.isNotBlank()) {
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

    fun stop(){
        tts!!.stop()
    }

    override fun onCleared() {
        tts!!.shutdown()
    }
}