package com.example.pract_22_2_var_10

import androidx.room.*

@Dao
interface MusicDao {
    @Insert
    suspend fun insert(item: MusicItem)

    @Query("SELECT * FROM music_items ORDER BY addedDate DESC")
    suspend fun getAll(): List<MusicItem>

    @Delete
    suspend fun delete(item: MusicItem)
}