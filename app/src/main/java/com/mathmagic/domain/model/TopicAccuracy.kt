package com.mathmagic.domain.model

data class TopicAccuracy(
    val topic: String,
    val totalAttempts: Int = 0,
    val correctAttempts: Int = 0,
) {
    val accuracy: Float get() = if (totalAttempts == 0) 1f else correctAttempts.toFloat() / totalAttempts
}
