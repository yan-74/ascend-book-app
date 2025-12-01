package com.example.bookreadingapp.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.material3.Text
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.data.repository.TTSRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale

@HiltViewModel
class TTSViewModel @Inject constructor(
    private val repository: TTSRepository,
    @ApplicationContext private val appContext: Context
) : ViewModel(), TextToSpeech.OnInitListener{
    private val _chapterText = MutableStateFlow("")
    val chapterText: StateFlow<String> = _chapterText

    private var tts: TextToSpeech? = null

    init {
        tts = TextToSpeech(appContext, this)
    }

    fun loadChapter(chapterId: Int){
        viewModelScope.launch {
            _chapterText.value = repository.loadChapterText(chapterId)
        }
    }

    override fun onInit(status: Int) {
        if(status == TextToSpeech.SUCCESS){
            tts!!.setLanguage(Locale.US)
        }
    }

    fun speak(){
        tts!!.speak(_chapterText.value, TextToSpeech.QUEUE_ADD, null, "")
    }

    fun stop(){
        tts!!.stop()
    }

    override fun onCleared() {
        tts!!.shutdown()
    }
}