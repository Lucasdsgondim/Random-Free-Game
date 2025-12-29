package com.example.randomfreegame.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: Int,
    val title: String,
    val thumbnailUrl: String,
    val platform: String?,
    val genre: String?,
    val releaseDate: String?,
    val createdAt: Long
)
