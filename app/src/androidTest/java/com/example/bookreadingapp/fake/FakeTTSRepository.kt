package com.example.bookreadingapp.fake

import com.example.bookreadingapp.data.repository.ITTSRepository
import com.example.bookreadingapp.ui.TTSState
import com.example.bookreadingapp.ui.TTSViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeTTSRepository : ITTSRepository {
    private val chapterTexts = mutableMapOf<Int, String>()

    private val _ttsState = MutableStateFlow<TTSState>(TTSState.Idle)
    override val ttsState: StateFlow<TTSState> = _ttsState

    private val _chapterText = MutableStateFlow("")
    override val chapterText: StateFlow<String> = _chapterText

    // Random fake chapters
    init {
        chapterTexts[1] = "This is chapter 1 text. It has multiple sentences. This is the third sentence."
        chapterTexts[2] = "This is chapter 2 text. Another sentence here."
        chapterTexts[3] = "This is chapter 3 text."
    }

    override suspend fun loadChapterText(chapterId: Int): String {
        return chapterTexts[chapterId] ?: "No chapter text found"
    }

    override suspend fun loadChapter(chapterId: Int) {
        val text = loadChapterText(chapterId)
        _chapterText.value = text
    }

    override fun speak() {
        if (_chapterText.value.isNotBlank() &&
            (_ttsState.value == TTSState.Idle || _ttsState.value == TTSState.Stopped)) {
            _ttsState.value = TTSState.Playing
        }
    }

    override fun pause() {
        if (_ttsState.value == TTSState.Playing) {
            _ttsState.value = TTSState.Paused
        }
    }

    override fun resume() {
        if (_ttsState.value == TTSState.Paused) {
            _ttsState.value = TTSState.Playing
        }
    }

    override fun stop() {
        _ttsState.value = TTSState.Stopped
    }
}

/*class FakeTTSViewModel : TTSViewModel(object : ITTSRepository {
    override val ttsState = MutableStateFlow(TTSState.Idle)
    override val chapterText = MutableStateFlow("Chapter content")
    override suspend fun loadChapter(id: Int) {}
    override suspend fun loadChapterText(id: Int) : String {return "blah"}
    override fun speak() {}
    override fun pause() {}
    override fun resume() {}
    override fun stop() {}
})*/