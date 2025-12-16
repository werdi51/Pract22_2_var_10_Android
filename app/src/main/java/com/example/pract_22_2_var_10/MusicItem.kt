package com.example.pract_22_2_var_10

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "music_items")
data class MusicItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Int = 0,
    val addedDate: Long = System.currentTimeMillis()
)