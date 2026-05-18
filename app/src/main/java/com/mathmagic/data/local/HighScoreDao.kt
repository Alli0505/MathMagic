package com.mathmagic.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HighScoreDao {
    @Insert
    suspend fun insert(entity: HighScoreEntity)

    @Query("SELECT * FROM high_scores WHERE `key` = :key ORDER BY points DESC LIMIT :limit")
    fun getTopScores(key: String, limit: Int = 5): Flow<List<HighScoreEntity>>

    @Query("SELECT MAX(points) FROM high_scores WHERE `key` = :key")
    suspend fun getBestPoints(key: String): Int?
}
