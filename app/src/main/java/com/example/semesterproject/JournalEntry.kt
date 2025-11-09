package com.example.semesterproject

import androidx.room.vo.Entity

@Entity
data class JournalEntry(
    @PrimaryKey (autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val date: String,//year-month-date
    val mood: String,
    val imageUri: String? = null //optional image
)
