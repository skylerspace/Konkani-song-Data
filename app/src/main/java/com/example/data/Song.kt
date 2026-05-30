package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class Song(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val englishTitle: String,
    val lyrics: String,
    val lyricsEnglish: String = "",
    val category: String,
    val isFavorite: Boolean = false,
    val firstLetter: String
)

@Entity(tableName = "app_settings")
data class AppSetting(
    @PrimaryKey val key: String,
    val value: String
)
