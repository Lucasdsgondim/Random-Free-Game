package com.example.randomfreegame.data.repository

import com.example.randomfreegame.domain.model.FavoriteSnapshot
import com.example.randomfreegame.domain.model.GameDetails
import com.example.randomfreegame.domain.model.GameSummary
import kotlinx.coroutines.flow.Flow

interface GamesRepository {
    suspend fun getAllGames(forceRefresh: Boolean = false): List<GameSummary>
    suspend fun getFilteredGames(
        platform: String?,
        category: String?,
        sort: String?
    ): List<GameSummary>

    suspend fun getGameDetails(id: Int): GameDetails

    fun observeFavorites(): Flow<List<FavoriteSnapshot>>
    fun observeFavoriteIds(): Flow<Set<Int>>
    suspend fun getFavoriteIds(): Set<Int>
    suspend fun upsertFavorite(summary: GameSummary)
    suspend fun removeFavorite(id: Int)
    suspend fun isFavorite(id: Int): Boolean

    suspend fun dismissGame(id: Int, dismissedAt: Long)
    suspend fun undismissGame(id: Int)
    suspend fun clearDismissed()
    suspend fun getDismissedIdsSince(cutoff: Long): Set<Int>
}
