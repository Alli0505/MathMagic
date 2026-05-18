package com.mathmagic.data.repository

import com.mathmagic.data.local.HighScoreDao
import com.mathmagic.data.local.HighScoreEntity
import com.mathmagic.domain.model.HighScore
import com.mathmagic.domain.repository.HighScoreRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class HighScoreRepositoryImpl @Inject constructor(
    private val dao: HighScoreDao,
) : HighScoreRepository {

    override fun getTopScores(key: String, limit: Int): Flow<List<HighScore>> =
        dao.getTopScores(key, limit).map { list -> list.map { it.toDomain() } }

    override suspend fun saveScore(score: HighScore) {
        dao.insert(score.toEntity())
    }

    override suspend fun getBestPoints(key: String): Int? = dao.getBestPoints(key)

    private fun HighScoreEntity.toDomain() = HighScore(id, key, points, correct, total, date)

    private fun HighScore.toEntity() = HighScoreEntity(
        key = key, points = points, correct = correct, total = total, date = date
    )
}
