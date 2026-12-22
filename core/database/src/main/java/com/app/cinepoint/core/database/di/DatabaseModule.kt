package com.app.cinepoint.core.database.di

import android.content.Context
import androidx.room.Room
import com.app.cinepoint.core.database.CinePointDatabase
import com.app.cinepoint.core.database.dao.MovieDao
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
class DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(context: Context): CinePointDatabase {
        return Room.databaseBuilder(
            context,
            CinePointDatabase::class.java,
            CinePointDatabase.DATABASE_NAME,
        ).fallbackToDestructiveMigration(dropAllTables = true)
            .build()
    }

    @Provides
    @Singleton
    fun provideMovieDao(database: CinePointDatabase): MovieDao = database.movieDao()
}
