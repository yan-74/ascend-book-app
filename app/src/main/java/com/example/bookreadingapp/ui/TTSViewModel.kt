package com.example.bookreadingapp.ui

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bookreadingapp.data.repository.TTSRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TTSViewModel(
    private val repository: TTSRepository,
    private val appContext: Context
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
        TODO("Not yet implemented")
    }
}