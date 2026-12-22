package com.app.cinepoint.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.app.cinepoint.core.data.di.DataModule
import com.app.cinepoint.core.database.di.DatabaseModule
import com.app.cinepoint.core.network.di.NetworkModule
import com.app.cinepoint.core.ui.di.DaggerViewModelFactory
import com.app.cinepoint.feature.moviedetail.di.MovieDetailModule
import com.app.cinepoint.feature.movielist.di.MovieListModule
import dagger.Binds
import dagger.BindsInstance
import dagger.Component
import dagger.Module
import javax.inject.Singleton

@Module
abstract class ViewModelFactoryModule {
    @Binds
    @Singleton
    abstract fun bindViewModelFactory(factory: DaggerViewModelFactory): ViewModelProvider.Factory
}

@Singleton
@Component(
    modules = [
        NetworkModule::class,
        DatabaseModule::class,
        DataModule::class,
        ViewModelFactoryModule::class,
        MovieListModule::class,
        MovieDetailModule::class,
    ],
)
interface AppComponent {
    val viewModelFactory: ViewModelProvider.Factory

    @Component.Factory
    interface Factory {
        fun create(@BindsInstance context: Context): AppComponent
    }
}
