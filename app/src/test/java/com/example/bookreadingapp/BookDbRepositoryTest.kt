package com.example.bookreadingapp

import com.example.bookreadingapp.fake.FakeBookDbRepository
import io.mockk.every
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

@OptIn(ExperimentalCoroutinesApi::class)
class BookDbRepositoryTest {

    private lateinit var dbRepo: FakeBookDbRepository

    @Before
    fun setup() {
        dbRepo = FakeBookDbRepository()
    }

    @After
    fun tearDown() {
        // Clean up mocks after each test
        unmockkAll()
    }

    @Test
    fun getAllChaptersTest() = runTest{

    }
}