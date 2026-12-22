package com.app.cinepoint.feature.moviedetail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.app.cinepoint.core.model.Genre
import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.Rating
import com.app.cinepoint.core.ui.R as CoreUiR
import com.app.cinepoint.core.ui.component.AppBackground
import com.app.cinepoint.core.ui.component.ErrorView
import com.app.cinepoint.core.ui.component.GlassScreenBox
import com.app.cinepoint.core.ui.component.GlassTopBar
import com.app.cinepoint.core.ui.component.LoadingView
import com.app.cinepoint.core.ui.theme.CinePointTheme
import com.app.cinepoint.core.ui.theme.LocalHazeState
import com.app.cinepoint.core.ui.theme.safeHazeSource
import com.app.cinepoint.core.ui.util.formatRating
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState

@Composable
fun MovieDetailRoute(
    movieId: Long,
    viewModel: MovieDetailViewModel,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState = rememberHazeState(),
) {
    LaunchedEffect(movieId) {
        viewModel.loadMovieDetails(movieId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    MovieDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRetry = { viewModel.loadMovieDetails(movieId, forceRefresh = true) },
        modifier = modifier,
        hazeState = hazeState,
    )
}

@Composable
fun MovieDetailScreen(
    uiState: MovieDetailUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState = rememberHazeState(),
) {
    CompositionLocalProvider(LocalHazeState provides hazeState) {
        GlassScreenBox(
            modifier = modifier,
            topBar = {
                GlassTopBar(
                    title = { Text(stringResource(R.string.movie_detail_title)) },
                    hazeState = hazeState,
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_back),
                                contentDescription = stringResource(R.string.navigate_back),
                            )
                        }
                    },
                )
            },
        ) { innerPadding ->
            when (uiState) {
                is MovieDetailUiState.Loading -> LoadingView(
                    modifier = Modifier
                        .safeHazeSource(state = hazeState, zIndex = 1f)
                        .padding(innerPadding),
                )

                is MovieDetailUiState.Error -> ErrorView(
                    message = uiState.message ?: stringResource(R.string.unknown_error),
                    onRetry = onRetry,
                    modifier = Modifier
                        .safeHazeSource(state = hazeState, zIndex = 1f)
                        .padding(innerPadding),
                )

                is MovieDetailUiState.Success -> {
                    MovieDetailContent(
                        movie = uiState.movie,
                        contentPadding = innerPadding,
                        modifier = Modifier
                            .fillMaxSize()
                            .safeHazeSource(state = hazeState, zIndex = 1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MovieDetailContent(
    movie: Movie,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier,
) {
    val layoutDirection = LocalLayoutDirection.current
    val imageUrl = movie.displayDetailImageUrl
    val title = movie.displayName
    val bannerPlaceholder = painterResource(CoreUiR.drawable.banner_placeholder)

    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp),
        ) {
            AsyncImage(
                model = imageUrl.ifBlank { null },
                contentDescription = title,
                placeholder = bannerPlaceholder,
                error = bannerPlaceholder,
                fallback = bannerPlaceholder,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                            ),
                        ),
                    ),
            )
        }

        Column(
            modifier = Modifier.padding(
                start = contentPadding.calculateStartPadding(layoutDirection) + 16.dp,
                top = 16.dp,
                end = contentPadding.calculateEndPadding(layoutDirection) + 16.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )

            if (movie.year > 0 || movie.movieLength > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (movie.year > 0) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_calendar),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = movie.year.toString(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (movie.year > 0 && movie.movieLength > 0) {
                        Spacer(modifier = Modifier.width(16.dp))
                    }
                    if (movie.movieLength > 0) {
                        Icon(
                            painter = painterResource(CoreUiR.drawable.ic_clock),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.length_format, movie.movieLength),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            val ratingParts = buildList {
                if (movie.rating.kp > 0.0) {
                    add(stringResource(R.string.rating_kp_format, formatRating(movie.rating.kp)))
                }
                if (movie.rating.imdb > 0.0) {
                    add(stringResource(R.string.rating_imdb_format, formatRating(movie.rating.imdb)))
                }
            }
            if (ratingParts.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = ratingParts.joinToString(" | "),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary,
                )
            }

            if (movie.genres.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(
                        R.string.genres_format,
                        movie.genres.joinToString { it.name },
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            val description = movie.displayDescription
            if (description.isNotBlank()) {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = stringResource(R.string.description_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                )
            }
        }
    }
}

@Preview
@Composable
private fun MovieDetailScreenPreview() {
    CinePointTheme {
        val hazeState = rememberHazeState()
        Box(modifier = Modifier.fillMaxSize()) {
            AppBackground(modifier = Modifier.safeHazeSource(state = hazeState, zIndex = 0f))
            MovieDetailScreen(
                uiState = MovieDetailUiState.Success(
                    movie = Movie(
                        id = 1143242,
                        name = "Джентльмены",
                        year = 2019,
                        movieLength = 113,
                        rating = Rating(kp = 8.7, imdb = 7.8),
                        genres = listOf(Genre("криминал"), Genre("комедия")),
                        description = "Один ушлый американец ещё со студенческих лет приторговывал наркотиками.",
                    ),
                ),
                onBackClick = {},
                onRetry = {},
                hazeState = hazeState,
            )
        }
    }
}
