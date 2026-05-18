package com.mathmagic.di

import android.content.Context
import androidx.room.Room
import com.mathmagic.data.local.MathMagicDatabase
import com.mathmagic.data.repository.HighScoreRepositoryImpl
import com.mathmagic.domain.repository.HighScoreRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MathMagicDatabase =
        Room.databaseBuilder(context, MathMagicDatabase::class.java, "mathmagic.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideHighScoreDao(db: MathMagicDatabase) = db.highScoreDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds
    @Singleton
    abstract fun bindHighScoreRepository(impl: HighScoreRepositoryImpl): HighScoreRepository
}
