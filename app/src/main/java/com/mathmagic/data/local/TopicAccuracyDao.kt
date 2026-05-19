package com.mathmagic.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface TopicAccuracyDao {
    @Query("SELECT * FROM topic_accuracy")
    suspend fun getAll(): List<TopicAccuracyEntity>

    @Query("SELECT * FROM topic_accuracy WHERE topic = :topic")
    suspend fun getByTopic(topic: String): TopicAccuracyEntity?

    @Upsert
    suspend fun upsert(entity: TopicAccuracyEntity)
}
