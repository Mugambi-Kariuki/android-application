package com.example.semesterproject

@Entity(tableName = "mood_tags")
data class MoodTag(
    @PrimaryKey val name: String,
    val emoji: String,
)
