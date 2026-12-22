package com.app.cinepoint.core.data.di

import com.app.cinepoint.core.data.local.MovieLocalDataSource
import com.app.cinepoint.core.data.local.RoomMovieLocalDataSource
import com.app.cinepoint.core.data.repository.MovieCollectionRepositoryImpl
import com.app.cinepoint.core.data.repository.MovieRepositoryImpl
import com.app.cinepoint.core.data.repository.TokenRepositoryImpl
import com.app.cinepoint.core.data.util.TimeProvider
import com.app.cinepoint.core.domain.repository.MovieCollectionRepository
import com.app.cinepoint.core.domain.repository.MovieRepository
import com.app.cinepoint.core.domain.repository.TokenRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import javax.inject.Singleton

@Module
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindMovieLocalDataSource(
        impl: RoomMovieLocalDataSource,
    ): MovieLocalDataSource

    @Binds
    @Singleton
    abstract fun bindMovieRepository(
        impl: MovieRepositoryImpl,
    ): MovieRepository

    @Binds
    @Singleton
    abstract fun bindMovieCollectionRepository(
        impl: MovieCollectionRepositoryImpl,
    ): MovieCollectionRepository

    @Binds
    @Singleton
    abstract fun bindTokenRepository(
        impl: TokenRepositoryImpl,
    ): TokenRepository

    companion object {
        @Provides
        @Singleton
        fun provideTimeProvider(): TimeProvider = TimeProvider(System::currentTimeMillis)
    }
}
