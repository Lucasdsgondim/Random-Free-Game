package com.example.randomfreegame.data.mapper

import com.example.randomfreegame.data.db.FavoriteEntity
import com.example.randomfreegame.data.network.GameDetailsDto
import com.example.randomfreegame.data.network.GameDto
import com.example.randomfreegame.domain.model.FavoriteSnapshot
import com.example.randomfreegame.domain.model.GameDetails
import com.example.randomfreegame.domain.model.GameSummary
import com.example.randomfreegame.domain.model.MinimumSystemRequirements
import com.example.randomfreegame.domain.model.Screenshot

fun GameDto.toSummary(): GameSummary =
    GameSummary(
        id = id,
        title = title,
        thumbnailUrl = thumbnail,
        shortDescription = shortDescription,
        genre = genre,
        platform = platform,
        publisher = publisher,
        releaseDate = releaseDate
    )

fun GameDetailsDto.toDetails(): GameDetails =
    GameDetails(
        id = id,
        title = title,
        thumbnailUrl = thumbnail,
        description = description,
        genre = genre,
        platform = platform,
        publisher = publisher,
        developer = developer,
        releaseDate = releaseDate,
        gameUrl = gameUrl,
        minimumSystemRequirements = minimumSystemRequirements?.let {
            MinimumSystemRequirements(
                os = it.os,
                processor = it.processor,
                memory = it.memory,
                graphics = it.graphics,
                storage = it.storage
            )
        },
        screenshots = screenshots?.map { Screenshot(it.id, it.image) }.orEmpty()
    )

fun FavoriteEntity.toSnapshot(): FavoriteSnapshot =
    FavoriteSnapshot(
        id = id,
        title = title,
        thumbnailUrl = thumbnailUrl,
        platform = platform,
        genre = genre,
        releaseDate = releaseDate,
        createdAt = createdAt
    )

fun GameSummary.toFavoriteEntity(createdAt: Long): FavoriteEntity =
    FavoriteEntity(
        id = id,
        title = title,
        thumbnailUrl = thumbnailUrl,
        platform = platform,
        genre = genre,
        releaseDate = releaseDate,
        createdAt = createdAt
    )
