package com.mathmagic.domain.usecase

import com.mathmagic.domain.model.HighScore
import com.mathmagic.domain.repository.HighScoreRepository
import javax.inject.Inject

class SaveHighScoreUseCase @Inject constructor(
    private val repository: HighScoreRepository,
) {
    suspend operator fun invoke(score: HighScore) = repository.saveScore(score)
}
