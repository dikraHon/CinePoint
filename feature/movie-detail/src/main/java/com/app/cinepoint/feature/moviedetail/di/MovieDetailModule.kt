package com.app.cinepoint.feature.moviedetail.di

import androidx.lifecycle.ViewModel
import com.app.cinepoint.core.ui.di.ViewModelKey
import com.app.cinepoint.feature.moviedetail.MovieDetailViewModel
import dagger.Binds
import dagger.Module
import dagger.multibindings.IntoMap

@Module
abstract class MovieDetailModule {

    @Binds
    @IntoMap
    @ViewModelKey(MovieDetailViewModel::class)
    abstract fun bindMovieDetailViewModel(viewModel: MovieDetailViewModel): ViewModel
}
