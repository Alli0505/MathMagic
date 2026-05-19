package com.mathmagic.domain.usecase

import com.mathmagic.domain.model.TopicAccuracy
import com.mathmagic.domain.repository.TopicAccuracyRepository
import javax.inject.Inject

class GetTopicAccuraciesUseCase @Inject constructor(
    private val repository: TopicAccuracyRepository,
) {
    suspend operator fun invoke(): List<TopicAccuracy> = repository.getAll()
}
