package com.example.bookreadingapp.data
import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import androidx.room.Index
import java.util.Date

@Entity(tableName = "books",
    // https://developer.android.com/training/data-storage/room/defining-data
    indices = [Index(value = ["bookName"],
        unique = true)]) // prevents a table from having two rows that contain the same set of values
data class Book (
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "bookId")
    var id: Int = 0,

    @ColumnInfo(name = "bookName")
    var bookName: String = "",

    @ColumnInfo(name = "authorName")
    var authorName: String = "",

    @ColumnInfo(name = "url")
    var url: String = "",

    @ColumnInfo(name = "lastAccessed")
    var lastAccessed: Date? = null,

    @ColumnInfo(name = "bookCoverPath")
    var bookCoverPath: String = ""

    /*constructor()

    constructor(bookName: String, authorName: String, url: String, lastAccessed: Date, bookCoverPath: String) {
        this.bookName = bookName
        this.authorName = authorName
        this.url = url
        this.lastAccessed = lastAccessed
        this.bookCoverPath = bookCoverPath
    }*/
)

//code taken from: https://stackoverflow.com/questions/50313525/room-using-date-field
//I copy and pasted the first response then it turned the Java code to Kotlin code
object DateConverter {
    @TypeConverter
    fun toDate(dateLong: Long?): Date? {
        return if (dateLong == null) null else Date(dateLong)
    }

    @TypeConverter
    fun fromDate(date: Date?): Long? {
        return date?.time
    }
}