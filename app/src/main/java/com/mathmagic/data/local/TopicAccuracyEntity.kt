package com.mathmagic.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "topic_accuracy")
data class TopicAccuracyEntity(
    @PrimaryKey val topic: String,
    @ColumnInfo(name = "total_attempts") val totalAttempts: Int = 0,
    @ColumnInfo(name = "correct_attempts") val correctAttempts: Int = 0,
)
