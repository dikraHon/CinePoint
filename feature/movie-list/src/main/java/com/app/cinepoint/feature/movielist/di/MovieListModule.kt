package com.app.cinepoint.feature.movielist.di

import androidx.lifecycle.ViewModel
import com.app.cinepoint.core.ui.di.ViewModelKey
import com.app.cinepoint.feature.movielist.MovieListViewModel
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module
abstract class MovieListModule {

    @Binds
    @IntoMap
    @ViewModelKey(MovieListViewModel::class)
    abstract fun bindMovieListViewModel(viewModel: MovieListViewModel): ViewModel
}
