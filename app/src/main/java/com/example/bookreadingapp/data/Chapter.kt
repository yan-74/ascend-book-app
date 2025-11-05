package com.example.bookreadingapp.data
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

//foreign key code taken from: https://medium.com/@vontonnie/connecting-room-tables-using-foreign-keys-c19450361603
@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = Book::class,
            parentColumns = arrayOf("bookId"),
            childColumns = arrayOf("bookId"),
            onUpdate = ForeignKey.CASCADE,
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Chapter (
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "chapterId")
    val chapterId: Int = 0,

    @ColumnInfo(name = "bookId")
    var bookId: Int = 0,

    @ColumnInfo(name = "chapterPath")
    var chapterPath: String = "",

    @ColumnInfo(name = "chapterTitle")
    var chapterTitle: String = ""

    /*constructor()

    constructor(bookId: Int, chapterPath: String, chapterTitle: String) {
        this.bookId = bookId
        this.chapterPath = chapterPath
        this.chapterTitle = chapterTitle
    }*/
)
