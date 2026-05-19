package com.mathmagic.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [HighScoreEntity::class, TopicAccuracyEntity::class], version = 2, exportSchema = false)
abstract class MathMagicDatabase : RoomDatabase() {
    abstract fun highScoreDao(): HighScoreDao
    abstract fun topicAccuracyDao(): TopicAccuracyDao
}
