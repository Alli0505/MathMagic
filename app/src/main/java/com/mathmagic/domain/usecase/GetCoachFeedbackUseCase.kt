package com.mathmagic.domain.usecase

import com.mathmagic.domain.ai.AiTutorService
import com.mathmagic.domain.engine.AdaptiveDifficultyEngine
import javax.inject.Inject

class GetCoachFeedbackUseCase @Inject constructor(
    private val ai: AiTutorService,
    private val engine: AdaptiveDifficultyEngine,
) {
    suspend operator fun invoke(
        modeId: String,
        difficulty: String,
        score: Int,
        total: Int,
        points: Int,
    ): String? {
        val weakTopics = engine.getWeakTopics()
        return ai.getCoachFeedback(
            modeLabel = modeIdToLabel(modeId),
            difficulty = difficulty,
            score = score,
            total = total,
            points = points,
            weakTopics = weakTopics,
        )
    }

    private fun modeIdToLabel(id: String) = when (id) {
        "counting" -> "Counting"
        "addition" -> "Add & Subtract"
        "multiplication" -> "Multiply & Divide"
        "fractions" -> "Fractions"
        "typeit" -> "Type It!"
        "memory" -> "Memory Flash"
        "gridsum" -> "Number Grid"
        "blitz" -> "Speed Blitz"
        else -> id
    }
}
