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
    @ApplicationContext private val appContext: Context
) : ViewModel(), TextToSpeech.OnInitListener{

    private val _chapterText = MutableStateFlow("")
    val chapterText: StateFlow<String> = _chapterText

    private val _ttsState = MutableStateFlow<TTSState>(TTSState.Preparing)
    val ttsState: StateFlow<TTSState> = _ttsState

    private var tts: TextToSpeech? = null
    private var isReady = false

    // Sentence tracking for pause/resume
    private var sentences: List<String> = emptyList()
    private var currentSentenceIndex: Int = 0

    init {
        tts = TextToSpeech(appContext, this)
    }

    fun loadChapter(chapterId: Int){
        viewModelScope.launch(Dispatchers.IO) {
            val text = repository.loadChapterText(chapterId)
            Log.d("TTS", "Loaded chapter text: ${text.take(50)}, ${chapterId}, STATE: ${_ttsState.value}")
            _chapterText.value = text

            // Split text into sentences and reset counter
            sentences = splitIntoSentences(text)
            currentSentenceIndex = 0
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

        tts?.setLanguage(Locale.US)

        // Set up utterance progress listener to track when sentences complete
        // https://developer.android.com/reference/android/speech/tts/UtteranceProgressListener
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            // Called when a sentence starts being read by tts
            override fun onStart(utteranceId: String?) {
                Log.d("TTS", "Started utterance: $utteranceId")
            }

            // Called after each sentence is read by tts
            override fun onDone(utteranceId: String?) {
                Log.d("TTS", "Completed utterance: $utteranceId, index: $currentSentenceIndex")

                // If we're still playing and there are more sentences, speak the next one
                if (_ttsState.value is TTSState.Playing && currentSentenceIndex < sentences.size) {
                    // speakNextSentence will call tts.speak() starting another utterance. This is the loop!
                    speakNextSentence()
                } else {
                    // We've finished all sentences
                    _ttsState.value = TTSState.Stopped
                    currentSentenceIndex = 0
                }
            }

            override fun onError(utteranceId: String?) {
                Log.e("TTS", "Error with utterance: $utteranceId")
                _ttsState.value = TTSState.Error("TTS playback error")
            }
        })

        _ttsState.value = TTSState.Idle
    }

    fun speak(){
        if (!isReady){
            Log.d("TTS", "TTS not ready yet, queuing text")
            return
        }

        if (sentences.isEmpty()) {
            Log.d("TTS", "No sentences to speak")
            return
        }

        // Start from the beginning
        currentSentenceIndex = 0
        _ttsState.value = TTSState.Playing
        speakNextSentence()
    }

    private fun speakNextSentence() {
        val sentence = sentences[currentSentenceIndex]
        Log.d("TTS", "Speaking sentence $currentSentenceIndex: ${sentence.take(50)}")

        // different than the above speak, this one is inside the tts object
        // flush queue of tts because this viewmodel handles queue via sentences list
        tts?.speak(
            sentence,
            TextToSpeech.QUEUE_FLUSH,
            null,
            // for logs inside utteranceprogresslistener
            "sentence_$currentSentenceIndex"
        )

        currentSentenceIndex++
    }

    fun pause(){
        if(_ttsState.value != TTSState.Playing){
            return
        }
        tts?.stop()

        // Move back one sentence since we interrupted the current one
        if (currentSentenceIndex > 0) {
            currentSentenceIndex--
        }

        _ttsState.value = TTSState.Paused
        Log.d("TTS", "Paused at sentence index: $currentSentenceIndex")
    }

    fun resume(){
        if (_ttsState.value != TTSState.Paused){
            return
        }

        _ttsState.value = TTSState.Playing
        speakNextSentence()
        Log.d("TTS", "Resumed from sentence index: $currentSentenceIndex")
    }

    fun stop(){
        tts?.stop()
        currentSentenceIndex = 0
        _ttsState.value = TTSState.Stopped
    }

    /**
     * Splits text into sentences using common sentence boundaries.
     * Uses Android's BreakIterator for proper sentence segmentation.
     */
    private fun splitIntoSentences(text: String): List<String> {
        if (text.isBlank()) return emptyList()

        // list of sentences
        val sentences = mutableListOf<String>()
        // https://developer.android.com/reference/kotlin/android/icu/text/BreakIterator
        val iterator = java.text.BreakIterator.getSentenceInstance(Locale.US)
        iterator.setText(text)

        var start = iterator.first()
        var end = iterator.next()

        while (end != java.text.BreakIterator.DONE) {
            val sentence = text.substring(start, end).trim()
            if (sentence.isNotBlank()) {
                sentences.add(sentence)
            }
            start = end
            end = iterator.next()
        }

        Log.d("TTS", "Split text into ${sentences.size} sentences")
        return sentences
    }

    override fun onCleared() {
        tts?.shutdown()
        super.onCleared()
    }
}