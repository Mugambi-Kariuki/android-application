package com.example.semesterproject

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface MoodDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(moodTag: MoodTag)

    @Update
    suspend fun update(moodTag: MoodTag)

    @Query("SELECT * FROM mood_tags")
    fun getAllMoods(): LiveData<List<MoodTag>>

}