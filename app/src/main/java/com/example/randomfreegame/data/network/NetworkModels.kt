package com.example.randomfreegame.data.network

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GameDto(
    val id: Int,
    val title: String,
    val thumbnail: String,
    @Json(name = "short_description") val shortDescription: String? = null,
    @Json(name = "game_url") val gameUrl: String? = null,
    val genre: String? = null,
    val platform: String? = null,
    val publisher: String? = null,
    val developer: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null
)

@JsonClass(generateAdapter = true)
data class GameDetailsDto(
    val id: Int,
    val title: String,
    val thumbnail: String,
    val description: String? = null,
    val genre: String? = null,
    val platform: String? = null,
    val publisher: String? = null,
    val developer: String? = null,
    @Json(name = "release_date") val releaseDate: String? = null,
    @Json(name = "game_url") val gameUrl: String? = null,
    @Json(name = "minimum_system_requirements") val minimumSystemRequirements: MinimumSystemRequirementsDto? = null,
    val screenshots: List<ScreenshotDto>? = null
)

@JsonClass(generateAdapter = true)
data class MinimumSystemRequirementsDto(
    val os: String? = null,
    val processor: String? = null,
    val memory: String? = null,
    val graphics: String? = null,
    val storage: String? = null
)

@JsonClass(generateAdapter = true)
data class ScreenshotDto(
    val id: Int,
    val image: String
)
