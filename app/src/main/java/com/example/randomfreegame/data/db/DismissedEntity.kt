package com.example.randomfreegame.data.db

import androidx.room.Entity

@Entity(
    tableName = "dismissed",
    primaryKeys = ["gameId"]
)
data class DismissedEntity(
    val gameId: Int,
    val dismissedAt: Long
)
