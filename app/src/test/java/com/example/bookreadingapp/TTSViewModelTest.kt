package com.example.bookreadingapp

import com.example.bookreadingapp.fake.FakeTTSRepository
import com.example.bookreadingapp.ui.TTSState
import com.example.bookreadingapp.ui.TTSViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class TTSViewModelTest {

    private lateinit var repository: FakeTTSRepository
    private lateinit var viewModel: TTSViewModel
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = FakeTTSRepository()
        viewModel = TTSViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialStateIsIdle() = runTest(testDispatcher) {
        // Assert
        assertEquals("Should start in Idle state",
            TTSState.Idle, viewModel.ttsState.value)
        assertEquals("Should have empty chapter text",
            "", viewModel.chapterText.value)
    }

    @Test
    fun loadChapterUpdatesText() = runTest(testDispatcher) {
        // Act
        viewModel.loadChapter(1)
        advanceUntilIdle()

        // Assert
        assertTrue("Should update chapter text",
            viewModel.chapterText.value.contains("chapter 1"))
    }

    @Test
    fun loadMultipleChaptersSequentially() = runTest(testDispatcher) {
        // Act
        viewModel.loadChapter(1)
        advanceUntilIdle()
        val chapter1Text = viewModel.chapterText.value

        viewModel.loadChapter(2)
        advanceUntilIdle()
        val chapter2Text = viewModel.chapterText.value

        // Assert
        assertTrue("Should load chapter 1", chapter1Text.contains("chapter 1"))
        assertTrue("Should load chapter 2", chapter2Text.contains("chapter 2"))
        assertNotEquals("Chapters should be different", chapter1Text, chapter2Text)
    }

    @Test
    fun speakTransitionsToPlaying() = runTest(testDispatcher) {
        // Arrange
        viewModel.loadChapter(1)
        advanceUntilIdle()

        // Act
        viewModel.speak()

        // Assert
        assertEquals("Should transition to Playing state",
            TTSState.Playing, viewModel.ttsState.value)
    }

    @Test
    fun speakWithoutLoadedChapterStaysIdle() = runTest(testDispatcher) {
        // Act
        viewModel.speak()

        // Assert
        assertEquals("Should remain in Idle state",
            TTSState.Idle, viewModel.ttsState.value)
    }

    @Test
    fun pauseTransitionsToPaused() = runTest(testDispatcher) {
        // Arrange
        viewModel.loadChapter(1)
        advanceUntilIdle()
        viewModel.speak()

        // Act
        viewModel.pause()

        // Assert
        assertEquals("Should transition to Paused state",
            TTSState.Paused, viewModel.ttsState.value)
    }

    @Test
    fun pauseWhenNotPlayingDoesNothing() = runTest(testDispatcher) {
        // Arrange
        viewModel.loadChapter(1)
        advanceUntilIdle()

        // Act
        viewModel.pause()

        // Assert
        assertEquals("Should remain in Idle state",
            TTSState.Idle, viewModel.ttsState.value)
    }

    @Test
    fun resumeTransitionsToPlaying() = runTest(testDispatcher) {
        // Arrange
        viewModel.loadChapter(1)
        advanceUntilIdle()
        viewModel.speak()
        viewModel.pause()

        // Act
        viewModel.resume()

        // Assert
        assertEquals("Should transition to Playing state",
            TTSState.Playing, viewModel.ttsState.value)
    }

    @Test
    fun resumeWhenNotPausedDoesNothing() = runTest(testDispatcher) {
        // Arrange
        viewModel.loadChapter(1)
        advanceUntilIdle()
        viewModel.speak()

        // Act
        viewModel.resume()

        // Assert
        assertEquals("Should remain in Playing state",
            TTSState.Playing, viewModel.ttsState.value)
    }

    @Test
    fun stopTransitionsToStopped() = runTest(testDispatcher) {
        // Arrange
        viewModel.loadChapter(1)
        advanceUntilIdle()
        viewModel.speak()

        // Act
        viewModel.stop()

        // Assert
        assertEquals("Should transition to Stopped state",
            TTSState.Stopped, viewModel.ttsState.value)
    }

    @Test
    fun canRestartAfterStop() = runTest(testDispatcher) {
        // Arrange
        viewModel.loadChapter(1)
        advanceUntilIdle()
        viewModel.speak()
        viewModel.stop()

        // Act
        viewModel.speak()

        // Assert
        assertEquals("Should transition to Playing again",
            TTSState.Playing, viewModel.ttsState.value)
    }

    @Test
    fun pauseResumeFlow() = runTest(testDispatcher) {
        // Arrange
        viewModel.loadChapter(1)
        advanceUntilIdle()

        // Act & Assert
        viewModel.speak()
        assertEquals("Should be Playing", TTSState.Playing, viewModel.ttsState.value)

        viewModel.pause()
        assertEquals("Should be Paused", TTSState.Paused, viewModel.ttsState.value)

        viewModel.resume()
        assertEquals("Should be Playing again", TTSState.Playing, viewModel.ttsState.value)
    }

    @Test
    fun stopPreventsResume() = runTest(testDispatcher) {
        // Arrange
        viewModel.loadChapter(1)
        advanceUntilIdle()
        viewModel.speak()
        viewModel.pause()

        // Act
        viewModel.stop()
        viewModel.resume()

        // Assert
        assertEquals("Should remain Stopped after resume attempt",
            TTSState.Stopped, viewModel.ttsState.value)
    }

    @Test
    fun loadChapterWhilePlaying() = runTest(testDispatcher) {
        // Arrange
        viewModel.loadChapter(1)
        advanceUntilIdle()
        viewModel.speak()

        // Act
        viewModel.loadChapter(2)
        advanceUntilIdle()

        // Assert
        assertTrue("Should load new chapter text",
            viewModel.chapterText.value.contains("chapter 2"))
    }

    @Test
    fun loadNonExistentChapter() = runTest(testDispatcher) {
        // Act
        viewModel.loadChapter(999)
        advanceUntilIdle()

        // Assert
        assertEquals("Should show error message",
            "No chapter text found", viewModel.chapterText.value)
    }

    @Test
    fun multipleStopCallsAreSafe() = runTest(testDispatcher) {
        // Arrange
        viewModel.loadChapter(1)
        advanceUntilIdle()
        viewModel.speak()

        // Act
        viewModel.stop()
        viewModel.stop()
        viewModel.stop()

        // Assert
        assertEquals("Should remain in Stopped state",
            TTSState.Stopped, viewModel.ttsState.value)
    }

    @Test
    fun stateTransitionsAreCorrect() = runTest(testDispatcher) {
        // Arrange
        val stateHistory = mutableListOf<TTSState>()
        viewModel.loadChapter(1)
        advanceUntilIdle()

        // Act & Collect states
        stateHistory.add(viewModel.ttsState.value) // Idle

        viewModel.speak()
        stateHistory.add(viewModel.ttsState.value) // Playing

        viewModel.pause()
        stateHistory.add(viewModel.ttsState.value) // Paused

        viewModel.resume()
        stateHistory.add(viewModel.ttsState.value) // Playing

        viewModel.stop()
        stateHistory.add(viewModel.ttsState.value) // Stopped

        // Assert
        assertEquals(5, stateHistory.size)
        assertEquals(TTSState.Idle, stateHistory[0])
        assertEquals(TTSState.Playing, stateHistory[1])
        assertEquals(TTSState.Paused, stateHistory[2])
        assertEquals(TTSState.Playing, stateHistory[3])
        assertEquals(TTSState.Stopped, stateHistory[4])
    }
}