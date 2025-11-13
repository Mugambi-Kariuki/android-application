package com.example.semesterproject

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val date: String, //format: yyyy-MM-dd
    val mood: String,
    val imageUri: String? = null
)