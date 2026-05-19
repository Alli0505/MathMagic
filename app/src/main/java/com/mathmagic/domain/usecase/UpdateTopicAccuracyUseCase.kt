package com.mathmagic.domain.usecase

import com.mathmagic.domain.repository.TopicAccuracyRepository
import javax.inject.Inject

class UpdateTopicAccuracyUseCase @Inject constructor(
    private val repository: TopicAccuracyRepository,
) {
    suspend operator fun invoke(topic: String, correct: Boolean) =
        repository.recordAttempt(topic, correct)
}
