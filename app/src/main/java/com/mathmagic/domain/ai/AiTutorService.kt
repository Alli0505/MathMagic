package com.mathmagic.domain.ai

interface AiTutorService {
    suspend fun getHint(questionText: String, correctAnswer: String): String?
    suspend fun getCoachFeedback(
        modeLabel: String,
        difficulty: String,
        score: Int,
        total: Int,
        points: Int,
        weakTopics: List<String>,
    ): String?
}
