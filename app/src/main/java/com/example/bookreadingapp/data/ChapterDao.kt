package com.example.bookreadingapp.data
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChapterDao {
    @Insert
    suspend fun insertChapter(chapter: Chapter)

    @Query("SELECT * FROM chapters WHERE bookId = :bookId")
    suspend fun getChaptersForBook(bookId: Int): Flow<List<Chapter>>
}