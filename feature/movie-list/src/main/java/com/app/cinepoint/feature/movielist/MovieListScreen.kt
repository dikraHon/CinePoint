package com.app.cinepoint.feature.movielist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.Rating
import com.app.cinepoint.core.ui.component.AppBackground
import com.app.cinepoint.core.ui.component.ErrorView
import com.app.cinepoint.core.ui.component.GlassScreenBox
import com.app.cinepoint.core.ui.component.GlassTopBar
import com.app.cinepoint.core.ui.component.LoadingView
import com.app.cinepoint.core.ui.component.MovieCard
import com.app.cinepoint.core.ui.theme.CinePointTheme
import com.app.cinepoint.core.ui.theme.LocalHazeState
import com.app.cinepoint.core.ui.theme.safeHazeSource
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState

private const val LOAD_MORE_THRESHOLD = 3

@Composable
fun MovieListRoute(
    viewModel: MovieListViewModel,
    onMovieClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState = rememberHazeState(),
    bottomBar: (@Composable () -> Unit)? = null,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MovieListScreen(
        uiState = uiState,
        onMovieClick = onMovieClick,
        onRetry = { viewModel.loadMovies(forceRefresh = true) },
        onLoadMore = viewModel::loadNextPage,
        modifier = modifier,
        hazeState = hazeState,
        bottomBar = bottomBar,
    )
}

@Composable
fun MovieListScreen(
    uiState: MovieListUiState,
    onMovieClick: (Long) -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState = rememberHazeState(),
    bottomBar: (@Composable () -> Unit)? = null,
) {
    val layoutDirection = LocalLayoutDirection.current

    CompositionLocalProvider(LocalHazeState provides hazeState) {
        GlassScreenBox(
            modifier = modifier,
            topBar = {
                GlassTopBar(
                    title = {
                        Text(
                            text = stringResource(R.string.movie_list_title),
                            fontWeight = FontWeight.Bold,
                        )
                    },
                    hazeState = hazeState,
                )
            },
            bottomBar = bottomBar,
        ) { innerPadding ->
            when (uiState) {
                is MovieListUiState.Loading -> LoadingView(
                    modifier = Modifier
                        .safeHazeSource(state = hazeState, zIndex = 1f)
                        .padding(innerPadding),
                )

                is MovieListUiState.Error -> ErrorView(
                    message = uiState.message ?: stringResource(R.string.unknown_error),
                    onRetry = onRetry,
                    modifier = Modifier
                        .safeHazeSource(state = hazeState, zIndex = 1f)
                        .padding(innerPadding),
                )

                is MovieListUiState.Success -> {
                    val listState = rememberLazyListState()
                    val shouldLoadMore by remember {
                        derivedStateOf {
                            val lastVisibleIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
                            val totalItems = listState.layoutInfo.totalItemsCount
                            totalItems > 0 && lastVisibleIndex >= totalItems - LOAD_MORE_THRESHOLD
                        }
                    }

                    LaunchedEffect(
                        shouldLoadMore,
                        uiState.hasNext,
                        uiState.isLoadingMore,
                        uiState.hasLoadMoreError,
                    ) {
                        if (
                            shouldLoadMore &&
                            uiState.hasNext &&
                            !uiState.isLoadingMore &&
                            !uiState.hasLoadMoreError
                        ) {
                            onLoadMore()
                        }
                    }

                    val listPadding = PaddingValues(
                        start = innerPadding.calculateStartPadding(layoutDirection) + 16.dp,
                        top = innerPadding.calculateTopPadding() + 16.dp,
                        end = innerPadding.calculateEndPadding(layoutDirection) + 16.dp,
                        bottom = innerPadding.calculateBottomPadding() + 16.dp,
                    )
                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .safeHazeSource(state = hazeState, zIndex = 1f),
                        contentPadding = listPadding,
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        items(uiState.movies, key = { it.id }) { movie ->
                            MovieCard(
                                movie = movie,
                                onClick = { onMovieClick(movie.id) },
                            )
                        }
                        if (uiState.isLoadingMore || uiState.hasLoadMoreError) {
                            item(key = "pagination_footer") {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    if (uiState.isLoadingMore) {
                                        CircularProgressIndicator()
                                    } else {
                                        Text(
                                            text = uiState.loadMoreErrorMessage
                                                ?: stringResource(R.string.unknown_error),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.error,
                                            textAlign = TextAlign.Center,
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Button(onClick = onLoadMore) {
                                            Text(stringResource(R.string.retry))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun MovieListScreenPreview() {
    CinePointTheme {
        val hazeState = rememberHazeState()
        Box(modifier = Modifier.fillMaxSize()) {
            AppBackground(modifier = Modifier.safeHazeSource(state = hazeState, zIndex = 0f))
            MovieListScreen(
                uiState = MovieListUiState.Success(
                    movies = listOf(
                        Movie(
                            id = 1143242,
                            name = "Джентльмены",
                            year = 2019,
                            rating = Rating(kp = 8.7),
                        ),
                        Movie(
                            id = 326,
                            name = "Побег из Шоушенка",
                            year = 1994,
                            rating = Rating(kp = 9.1),
                        ),
                    ),
                    hasNext = true,
                ),
                onMovieClick = {},
                onRetry = {},
                onLoadMore = {},
                hazeState = hazeState,
            )
        }
    }
}
