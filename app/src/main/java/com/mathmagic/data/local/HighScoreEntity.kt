package com.mathmagic.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "high_scores")
data class HighScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val key: String,
    val points: Int,
    val correct: Int,
    val total: Int,
    val date: String,
    val createdAt: Long = System.currentTimeMillis(),
)
