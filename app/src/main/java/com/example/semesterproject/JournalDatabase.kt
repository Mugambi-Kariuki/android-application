package com.example.semesterproject

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

import androidx.room.processor.Context

@Database(entities = [JournalEntry::class], version = 1)
abstract class JournalDatabase: RoomDatabase() {
    abstract fun journalDao(): JournalDao
    abstract fun moodDao(): MoodDao
    companion object {
        @Volatile
        private var INSTANCE: JournalDatabase? = null

        fun getInstance(context: Context): JournalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    JournalDatabase::class.java,
                    "journal_database"
                ).build()
                INSTANCE = instance
                instance
            }
            }
        }
}
