package com.mathmagic.domain.model

data class HighScore(
    val id: Long = 0,
    val key: String,
    val points: Int,
    val correct: Int,
    val total: Int,
    val date: String,
)
