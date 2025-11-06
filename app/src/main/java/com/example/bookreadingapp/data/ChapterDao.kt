package com.example.bookreadingapp.data
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Insert
    suspend fun insertChapter(chapter: Chapter)

    @Query("SELECT * FROM chapters WHERE bookId = :bookId")
    fun getChaptersForBook(bookId: Int): Flow<List<Chapter>>

    @Update
    suspend fun updateChapter(chapter: Chapter)
}