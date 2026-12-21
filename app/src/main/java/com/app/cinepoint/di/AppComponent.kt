package com.app.cinepoint.di

import com.app.cinepoint.core.data.di.DataModule
import com.app.cinepoint.core.network.di.NetworkModule
import com.app.cinepoint.core.ui.di.DaggerViewModelFactory
import com.app.cinepoint.feature.moviedetail.di.MovieDetailModule
import com.app.cinepoint.feature.movielist.di.MovieListModule
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(
    modules = [
        NetworkModule::class,
        DataModule::class,
        MovieListModule::class,
        MovieDetailModule::class
    ]
)
interface AppComponent {
    val viewModelFactory: DaggerViewModelFactory

    @Component.Factory
    interface Factory {
        fun create(): AppComponent
    }
}
