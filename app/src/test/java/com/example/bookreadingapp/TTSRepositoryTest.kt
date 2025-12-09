package com.example.bookreadingapp

import android.util.Log
import com.example.bookreadingapp.data.Chapter
import com.example.bookreadingapp.fake.FakeBookDbRepository
import com.example.bookreadingapp.data.repository.TTSRepository
import com.example.bookreadingapp.ui.TTSState
import io.mockk.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import android.content.Context
import java.io.File
import java.nio.file.Path
import kotlin.io.path.*

@OptIn(ExperimentalCoroutinesApi::class)
class TTSRepositoryTest {

    private lateinit var dbRepo: FakeBookDbRepository
    private lateinit var context: Context
    private lateinit var ttsRepository: TTSRepository
    private lateinit var tempDir: Path

    @Before
    fun setup() {
        // Mock Log
        mockkStatic(Log::class)
        every { Log.d(any(), any()) } returns 0
        every { Log.e(any(), any()) } returns 0
        every { Log.i(any(), any()) } returns 0
        every { Log.v(any(), any()) } returns 0

        // Create temp directory
        // https://kotlinlang.org/api/core/kotlin-stdlib/kotlin.io.path/create-temp-directory.html
        tempDir = createTempDirectory(prefix = "tts_test_")

        context = mockk(relaxed = true)
        dbRepo = FakeBookDbRepository()

        ttsRepository = TTSRepository(dbRepo, context)
    }

    @After
    fun tearDown() {
        unmockkAll()
        tempDir.toFile().deleteRecursively()
    }

    @Test
    fun initializesWithPreparingState() = runTest {
        assertEquals("Should start in Preparing state",
            TTSState.Preparing, ttsRepository.ttsState.value)
    }

    @Test
    fun loadsChapterTextSuccessfully() = runTest {
        val chapterText = "This is chapter one text."

        // Create temp file with kotlin.io.path
        val chapterFile = tempDir.resolve("chapter1.txt")
        chapterFile.writeText(chapterText)

        val existing = dbRepo.getChapter(1)!!
        dbRepo.updateChapter(existing.copy(chapterTextPath = chapterFile.toFile().absolutePath))

        val result = ttsRepository.loadChapterText(1)

        assertEquals(chapterText, result)
    }

    @Test
    fun returnsErrorWhenChapterFileNotFound() = runTest {
        val existing = dbRepo.getChapter(1)!!
        dbRepo.updateChapter(existing.copy(chapterTextPath = tempDir.resolve("nope.txt").toString()))

        val result = ttsRepository.loadChapterText(1)

        assertEquals("No chapter text file found", result)
    }

    @Test
    fun returnsEmptyWhenChapterNotInDb() = runTest {
        val result = ttsRepository.loadChapterText(999)

        assertEquals("Should return empty string", "", result)
    }

    @Test
    fun handlesEmptyChapterText() = runTest {
        val emptyFile = tempDir.resolve("empty.txt")
        emptyFile.writeText("")

        val chapter = dbRepo.getChapter(2)!!
        dbRepo.updateChapter(chapter.copy(chapterTextPath = emptyFile.toFile().absolutePath))

        val result = ttsRepository.loadChapterText(2)

        assertEquals("", result)
    }

    @Test
    fun loadsDifferentChaptersSequentially() = runTest {
        val file1 = tempDir.resolve("chapter_a.txt").apply { writeText("Chapter A content.") }
        val file2 = tempDir.resolve("chapter_b.txt").apply { writeText("Chapter B content.") }

        val ch1 = dbRepo.getChapter(1)!!
        dbRepo.updateChapter(ch1.copy(chapterTextPath = file1.toFile().absolutePath))

        val ch2 = dbRepo.getChapter(2)!!
        dbRepo.updateChapter(ch2.copy(chapterTextPath = file2.toFile().absolutePath))

        val first = ttsRepository.loadChapterText(1)
        val second = ttsRepository.loadChapterText(2)

        assertEquals("Chapter A content.", first)
        assertEquals("Chapter B content.", second)
    }

    @Test
    fun handlesLongChapterText() = runTest {
        val longText = "Sentence one. ".repeat(100)

        val longFile = tempDir.resolve("long.txt")
        longFile.writeText(longText)

        val chapter = dbRepo.getChapter(1)!!
        dbRepo.updateChapter(chapter.copy(chapterTextPath = longFile.toFile().absolutePath))

        val result = ttsRepository.loadChapterText(1)

        assertEquals(longText, result)
    }

    @Test
    fun handlesSpecialCharactersInText() = runTest {
        val specialText = "Quote: \"Hello!\" Em-dash—like this. Apostrophe's here."

        val f = tempDir.resolve("special.txt")
        f.writeText(specialText)

        val chapter = dbRepo.getChapter(1)!!
        dbRepo.updateChapter(chapter.copy(chapterTextPath = f.toFile().absolutePath))

        val result = ttsRepository.loadChapterText(1)

        assertEquals(specialText, result)
    }

    @Test
    fun handlesMultipleSentences() = runTest {
        val multi = "First sentence. Second sentence! Third sentence?"

        val f = tempDir.resolve("multi.txt")
        f.writeText(multi)

        val chapter = dbRepo.getChapter(1)!!
        dbRepo.updateChapter(chapter.copy(chapterTextPath = f.toFile().absolutePath))

        val result = ttsRepository.loadChapterText(1)

        assertEquals(multi, result)
    }


    @Test
    fun readsTextWithUTF8Encoding() = runTest {
        val utf8 = "Text with émojis 🎉 and spécial çharacters"

        val f = tempDir.resolve("utf8.txt")
        f.writeText(utf8, Charsets.UTF_8)

        val chapter = dbRepo.getChapter(1)!!
        dbRepo.updateChapter(chapter.copy(chapterTextPath = f.toFile().absolutePath))

        val result = ttsRepository.loadChapterText(1)

        assertEquals(utf8, result)
    }

    @Test
    fun callsDbRepoCorrectly() = runTest {
        val file = tempDir.resolve("test.txt")
        file.writeText("Test content")

        val chapter = dbRepo.getChapter(1)!!
        dbRepo.updateChapter(chapter.copy(chapterTextPath = file.toFile().absolutePath))

        // Just verify repeated loads return same result
        val one = ttsRepository.loadChapterText(1)
        val two = ttsRepository.loadChapterText(1)
        val three = ttsRepository.loadChapterText(1)

        assertEquals("Test content", one)
        assertEquals("Test content", two)
        assertEquals("Test content", three)
    }

    @Test
    fun handlesMissingFile() = runTest {
        val missingFile = tempDir.resolve("missing.txt") // not created

        val chapter = dbRepo.getChapter(1)!!
        dbRepo.updateChapter(chapter.copy(chapterTextPath = missingFile.toFile().absolutePath))

        val result = ttsRepository.loadChapterText(1)

        assertEquals("No chapter text file found", result)
    }
}