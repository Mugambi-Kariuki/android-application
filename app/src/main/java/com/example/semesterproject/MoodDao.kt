package com.example.semesterproject

import androidx.lifecycle.LiveData

@Dao
interface MoodDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(moodTag: MoodTag)

    @Update
    suspend fun update(moodTag: MoodTag)

    @Query("SELECT * FROM mood_tags")
    fun getAllMoods(): LiveData<List<MoodTag>>

}