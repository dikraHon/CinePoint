package com.app.cinepoint

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.app.cinepoint.feature.moviedetail.MovieDetailScreen
import com.app.cinepoint.feature.moviedetail.MovieDetailViewModel
import com.app.cinepoint.feature.moviedetail.navigation.MovieDetailNavKey
import com.app.cinepoint.feature.movielist.MovieListScreen
import com.app.cinepoint.feature.movielist.MovieListViewModel
import com.app.cinepoint.feature.movielist.navigation.MovieListNavKey
import com.app.cinepoint.ui.theme.CinePointTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appComponent = (application as CinePointApp).appComponent
        val viewModelFactory = appComponent.viewModelFactory

        setContent {
            CinePointTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val backstack = rememberNavBackStack(MovieListNavKey)

                    val entryProvider = entryProvider {
                        entry<MovieListNavKey> {
                            val viewModel: MovieListViewModel = viewModel(factory = viewModelFactory)
                            MovieListScreen(
                                viewModel = viewModel,
                                onMovieClick = { movieId ->
                                    backstack.add(MovieDetailNavKey(movieId))
                                }
                            )
                        }
                        entry<MovieDetailNavKey> { key ->
                            val viewModel: MovieDetailViewModel = viewModel(factory = viewModelFactory)
                            MovieDetailScreen(
                                movieId = key.movieId,
                                viewModel = viewModel,
                                onBackClick = {
                                    if (backstack.size > 1) {
                                        backstack.removeAt(backstack.lastIndex)
                                    }
                                }
                            )
                        }
                    }

                    NavDisplay(
                        backStack = backstack,
                        onBack = {
                            if (backstack.size > 1) {
                                backstack.removeAt(backstack.lastIndex)
                            }
                        },
                        entryProvider = entryProvider
                    )
                }
            }
        }
    }
}
