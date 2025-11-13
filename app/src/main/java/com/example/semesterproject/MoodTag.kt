package com.example.semesterproject

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "mood_tags")
data class MoodTag(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val emoji: String
)
