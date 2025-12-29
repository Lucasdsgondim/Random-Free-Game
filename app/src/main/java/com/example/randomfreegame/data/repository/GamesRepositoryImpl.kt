package com.example.randomfreegame.data.repository

import com.example.randomfreegame.data.db.DismissedDao
import com.example.randomfreegame.data.db.DismissedEntity
import com.example.randomfreegame.data.db.FavoriteDao
import com.example.randomfreegame.data.mapper.toDetails
import com.example.randomfreegame.data.mapper.toFavoriteEntity
import com.example.randomfreegame.data.mapper.toSnapshot
import com.example.randomfreegame.data.mapper.toSummary
import com.example.randomfreegame.data.network.FreeToGameApi
import com.example.randomfreegame.domain.model.FavoriteSnapshot
import com.example.randomfreegame.domain.model.GameDetails
import com.example.randomfreegame.domain.model.GameSummary
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GamesRepositoryImpl @Inject constructor(
    private val api: FreeToGameApi,
    private val favoriteDao: FavoriteDao,
    private val dismissedDao: DismissedDao
) : GamesRepository {

    private data class CacheEntry<T>(val data: T, val timestamp: Long)

    private val cache = ConcurrentHashMap<String, CacheEntry<List<GameSummary>>>()
    private val cacheTtlMs = 10 * 60 * 1000L

    override suspend fun getAllGames(forceRefresh: Boolean): List<GameSummary> {
        val key = "games:all"
        return getCachedOrFetch(key, forceRefresh) {
            api.getGames().map { it.toSummary() }
        }
    }

    override suspend fun getFilteredGames(
        platform: String?,
        category: String?,
        sort: String?
    ): List<GameSummary> {
        val normalizedPlatform = platform?.takeIf { it != "all" }
        val key = "games:${platform ?: "all"}:${category ?: "none"}:${sort ?: "none"}"
        return getCachedOrFetch(key, forceRefresh = false) {
            api.getGames(
                platform = normalizedPlatform,
                category = category,
                sortBy = sort
            ).map { it.toSummary() }
        }
    }

    override suspend fun getGameDetails(id: Int): GameDetails =
        withBackoff { api.getGame(id).toDetails() }

    override fun observeFavorites(): Flow<List<FavoriteSnapshot>> =
        favoriteDao.observeAll().map { list -> list.map { it.toSnapshot() } }

    override fun observeFavoriteIds(): Flow<Set<Int>> =
        favoriteDao.observeIds().map { ids -> ids.toSet() }

    override suspend fun getFavoriteIds(): Set<Int> =
        favoriteDao.getIds().toSet()

    override suspend fun upsertFavorite(summary: GameSummary) {
        favoriteDao.upsert(summary.toFavoriteEntity(System.currentTimeMillis()))
    }

    override suspend fun removeFavorite(id: Int) {
        favoriteDao.deleteById(id)
    }

    override suspend fun isFavorite(id: Int): Boolean =
        favoriteDao.getById(id) != null

    override suspend fun dismissGame(id: Int, dismissedAt: Long) {
        dismissedDao.upsert(DismissedEntity(gameId = id, dismissedAt = dismissedAt))
    }

    override suspend fun undismissGame(id: Int) {
        dismissedDao.deleteByGameId(id)
    }

    override suspend fun clearDismissed() {
        dismissedDao.clear()
    }

    override suspend fun getDismissedIdsSince(cutoff: Long): Set<Int> =
        dismissedDao.getDismissedIdsSince(cutoff).toSet()

    private suspend fun getCachedOrFetch(
        key: String,
        forceRefresh: Boolean,
        fetcher: suspend () -> List<GameSummary>
    ): List<GameSummary> {
        val now = System.currentTimeMillis()
        val cached = cache[key]
        if (!forceRefresh && cached != null && now - cached.timestamp < cacheTtlMs) {
            return cached.data
        }
        val fresh = withBackoff(block = fetcher)
        cache[key] = CacheEntry(fresh, now)
        return fresh
    }

    private suspend fun <T> withBackoff(
        maxAttempts: Int = 3,
        initialDelayMs: Long = 300,
        factor: Double = 2.0,
        block: suspend () -> T
    ): T {
        var delayMs = initialDelayMs
        var lastError: Throwable? = null
        repeat(maxAttempts) { attempt ->
            try {
                return block()
            } catch (error: Throwable) {
                lastError = error
                if (attempt < maxAttempts - 1) {
                    delay(delayMs)
                    delayMs = (delayMs * factor).toLong()
                }
            }
        }
        throw lastError ?: IllegalStateException("Unknown network error")
    }
}
