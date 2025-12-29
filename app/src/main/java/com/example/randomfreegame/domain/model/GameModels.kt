package com.example.randomfreegame.domain.model

data class GameSummary(
    val id: Int,
    val title: String,
    val thumbnailUrl: String,
    val shortDescription: String?,
    val genre: String?,
    val platform: String?,
    val publisher: String?,
    val releaseDate: String?
)

data class GameDetails(
    val id: Int,
    val title: String,
    val thumbnailUrl: String,
    val description: String?,
    val genre: String?,
    val platform: String?,
    val publisher: String?,
    val developer: String?,
    val releaseDate: String?,
    val gameUrl: String?,
    val minimumSystemRequirements: MinimumSystemRequirements?,
    val screenshots: List<Screenshot>
)

data class MinimumSystemRequirements(
    val os: String?,
    val processor: String?,
    val memory: String?,
    val graphics: String?,
    val storage: String?
)

data class Screenshot(
    val id: Int,
    val imageUrl: String
)

data class FavoriteSnapshot(
    val id: Int,
    val title: String,
    val thumbnailUrl: String,
    val platform: String?,
    val genre: String?,
    val releaseDate: String?,
    val createdAt: Long
)
