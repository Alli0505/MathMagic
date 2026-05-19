package com.mathmagic.domain.engine

import com.mathmagic.domain.usecase.GetTopicAccuraciesUseCase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdaptiveDifficultyEngine @Inject constructor(
    private val getTopicAccuracies: GetTopicAccuraciesUseCase,
) {
    /** Returns topics the child struggles with most (lowest accuracy, min 5 attempts). */
    suspend fun getWeakTopics(minAttempts: Int = 5): List<String> =
        getTopicAccuracies()
            .filter { it.totalAttempts >= minAttempts }
            .sortedBy { it.accuracy }
            .take(2)
            .map { it.topic }

    /** Returns a map of topic → error rate (0–1), higher = weaker, for weighted generation. */
    suspend fun getTopicWeights(): Map<String, Float> =
        getTopicAccuracies().associate { acc ->
            val errorRate = if (acc.totalAttempts < 3) 0.5f
            else 1f - acc.accuracy
            acc.topic to errorRate
        }
}
