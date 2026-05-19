package com.mathmagic.domain.usecase

import com.mathmagic.domain.ai.AiTutorService
import javax.inject.Inject

class GetHintUseCase @Inject constructor(
    private val ai: AiTutorService,
) {
    suspend operator fun invoke(questionText: String, correctAnswer: String): String? =
        ai.getHint(questionText, correctAnswer)
}
