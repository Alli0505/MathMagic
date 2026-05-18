package com.mathmagic.domain.repository

import com.mathmagic.domain.model.HighScore
import kotlinx.coroutines.flow.Flow

interface HighScoreRepository {
    fun getTopScores(key: String, limit: Int = 5): Flow<List<HighScore>>
    suspend fun saveScore(score: HighScore)
    suspend fun getBestPoints(key: String): Int?
}
