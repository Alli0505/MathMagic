package com.mathmagic.domain.repository

import com.mathmagic.domain.model.TopicAccuracy

interface TopicAccuracyRepository {
    suspend fun getAll(): List<TopicAccuracy>
    suspend fun recordAttempt(topic: String, correct: Boolean)
}
