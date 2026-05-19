package com.mathmagic.data.repository

import com.mathmagic.data.local.TopicAccuracyDao
import com.mathmagic.data.local.TopicAccuracyEntity
import com.mathmagic.domain.model.TopicAccuracy
import com.mathmagic.domain.repository.TopicAccuracyRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TopicAccuracyRepositoryImpl @Inject constructor(
    private val dao: TopicAccuracyDao,
) : TopicAccuracyRepository {

    override suspend fun getAll(): List<TopicAccuracy> =
        dao.getAll().map { it.toDomain() }

    override suspend fun recordAttempt(topic: String, correct: Boolean) {
        val current = dao.getByTopic(topic)
        val updated = if (current == null) {
            TopicAccuracyEntity(topic, 1, if (correct) 1 else 0)
        } else {
            current.copy(
                totalAttempts = current.totalAttempts + 1,
                correctAttempts = if (correct) current.correctAttempts + 1 else current.correctAttempts,
            )
        }
        dao.upsert(updated)
    }
}

private fun TopicAccuracyEntity.toDomain() = TopicAccuracy(
    topic = topic,
    totalAttempts = totalAttempts,
    correctAttempts = correctAttempts,
)
