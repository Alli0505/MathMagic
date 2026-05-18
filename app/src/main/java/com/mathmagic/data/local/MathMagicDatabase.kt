package com.mathmagic.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [HighScoreEntity::class], version = 1, exportSchema = false)
abstract class MathMagicDatabase : RoomDatabase() {
    abstract fun highScoreDao(): HighScoreDao
}
