package com.example.randomfreegame.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface DismissedDao {
    @Query("SELECT gameId FROM dismissed WHERE dismissedAt >= :cutoff")
    suspend fun getDismissedIdsSince(cutoff: Long): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DismissedEntity)

    @Query("DELETE FROM dismissed WHERE gameId = :gameId")
    suspend fun deleteByGameId(gameId: Int)

    @Query("DELETE FROM dismissed")
    suspend fun clear()
}
