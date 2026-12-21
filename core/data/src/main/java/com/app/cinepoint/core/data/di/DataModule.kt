package com.app.cinepoint.core.data.di

import com.app.cinepoint.core.data.repository.MovieRepositoryImpl
import com.app.cinepoint.core.domain.repository.MovieRepository
import dagger.Binds
import dagger.Module
import javax.inject.Singleton

@Module
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindMovieRepository(
        impl: MovieRepositoryImpl
    ): MovieRepository
}
