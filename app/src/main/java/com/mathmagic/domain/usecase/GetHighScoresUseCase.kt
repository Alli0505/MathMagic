package com.mathmagic.domain.usecase

import com.mathmagic.domain.model.HighScore
import com.mathmagic.domain.repository.HighScoreRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetHighScoresUseCase @Inject constructor(
    private val repository: HighScoreRepository,
) {
    operator fun invoke(key: String): Flow<List<HighScore>> = repository.getTopScores(key)
    suspend fun getBest(key: String): Int? = repository.getBestPoints(key)
}
