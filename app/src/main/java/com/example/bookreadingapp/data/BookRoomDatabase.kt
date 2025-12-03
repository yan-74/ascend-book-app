package com.example.bookreadingapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database (entities = [(Book::class), (Chapter::class)], version = 2)
//code taken from: https://stackoverflow.com/questions/50313525/room-using-date-field
@TypeConverters(DateConverter::class)

abstract class BookRoomDatabase: RoomDatabase() {

    abstract fun bookDao(): BookDao
    abstract fun chapterDao(): ChapterDao

    companion object {
        private var INSTANCE: BookRoomDatabase? = null

        fun getInstance(context: Context): BookRoomDatabase {
            synchronized(this) {
                var instance = INSTANCE
                if (instance == null) {
                    instance = Room.databaseBuilder(
                        context.applicationContext,
                        BookRoomDatabase::class.java,
                        "book_database"
                    ).fallbackToDestructiveMigration(true).build()
                    INSTANCE = instance
                }
                return instance
            }
        }
    }
}
