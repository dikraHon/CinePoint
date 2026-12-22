package com.app.cinepoint

import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.app.cinepoint.core.ui.R as CoreUiR
import com.app.cinepoint.core.ui.component.AppBackground
import com.app.cinepoint.core.ui.component.GlassBottomBar
import com.app.cinepoint.core.ui.component.GlassScreenBox
import com.app.cinepoint.core.ui.component.GlassTopBar
import com.app.cinepoint.core.ui.theme.CinePointTheme
import com.app.cinepoint.core.ui.theme.LocalHazeState
import com.app.cinepoint.core.ui.theme.safeHazeSource
import com.app.cinepoint.feature.moviedetail.MovieDetailRoute
import com.app.cinepoint.feature.moviedetail.MovieDetailViewModel
import com.app.cinepoint.feature.moviedetail.navigation.MovieDetailNavKey
import com.app.cinepoint.feature.movielist.MovieListRoute
import com.app.cinepoint.feature.movielist.MovieListViewModel
import com.app.cinepoint.feature.movielist.navigation.MovieListNavKey
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.rememberHazeState

private enum class AppTab(
    @param:StringRes val labelRes: Int,
    @param:DrawableRes val iconRes: Int,
    @param:DrawableRes val selectedIconRes: Int,
) {
    MOVIES(
        labelRes = R.string.tab_movies,
        iconRes = CoreUiR.drawable.ic_movies,
        selectedIconRes = CoreUiR.drawable.ic_movies_filled,
    ),
    COLLECTIONS(
        labelRes = R.string.tab_collections,
        iconRes = CoreUiR.drawable.ic_collections,
        selectedIconRes = CoreUiR.drawable.ic_collections_filled,
    ),
    FAVORITES(
        labelRes = R.string.tab_favorites,
        iconRes = CoreUiR.drawable.ic_favorites,
        selectedIconRes = CoreUiR.drawable.ic_favorites_filled,
    ),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        val viewModelFactory = (application as CinePointApp).appComponent.viewModelFactory

        setContent {
            CinePointTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    val backStack = rememberNavBackStack(MovieListNavKey)

                    NavDisplay(
                        backStack = backStack,
                        onBack = { backStack.popSafely() },
                        entryDecorators = listOf(
                            rememberSaveableStateHolderNavEntryDecorator(),
                            rememberViewModelStoreNavEntryDecorator(),
                        ),
                        entryProvider = entryProvider {
                            entry<MovieListNavKey> {
                                var selectedTab by rememberSaveable { mutableStateOf(AppTab.MOVIES) }
                                val hazeState = rememberHazeState()
                                val bottomBar: @Composable () -> Unit = {
                                    CinePointBottomBar(
                                        selectedTab = selectedTab,
                                        onTabSelected = { selectedTab = it },
                                        hazeState = hazeState,
                                    )
                                }

                                CompositionLocalProvider(LocalHazeState provides hazeState) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        AppBackground(
                                            modifier = Modifier.safeHazeSource(state = hazeState, zIndex = 0f),
                                        )
                                        when (selectedTab) {
                                            AppTab.MOVIES -> {
                                                val viewModel: MovieListViewModel = viewModel(factory = viewModelFactory)
                                                MovieListRoute(
                                                    viewModel = viewModel,
                                                    onMovieClick = { movieId ->
                                                        backStack.add(MovieDetailNavKey(movieId))
                                                    },
                                                    hazeState = hazeState,
                                                    bottomBar = bottomBar,
                                                )
                                            }

                                            AppTab.COLLECTIONS -> {
                                                EmptyTabScreen(
                                                    titleRes = R.string.tab_collections,
                                                    illustrationRes = CoreUiR.drawable.img_empty_collections,
                                                    messageRes = R.string.collections_empty_message,
                                                    hazeState = hazeState,
                                                    bottomBar = bottomBar,
                                                )
                                            }

                                            AppTab.FAVORITES -> {
                                                EmptyTabScreen(
                                                    titleRes = R.string.tab_favorites,
                                                    illustrationRes = CoreUiR.drawable.img_empty_favorites,
                                                    messageRes = R.string.favorites_empty_message,
                                                    hazeState = hazeState,
                                                    bottomBar = bottomBar,
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            entry<MovieDetailNavKey> { key ->
                                val hazeState = rememberHazeState()
                                val viewModel: MovieDetailViewModel = viewModel(factory = viewModelFactory)
                                CompositionLocalProvider(LocalHazeState provides hazeState) {
                                    Box(modifier = Modifier.fillMaxSize()) {
                                        AppBackground(
                                            modifier = Modifier.safeHazeSource(state = hazeState, zIndex = 0f),
                                        )
                                        MovieDetailRoute(
                                            movieId = key.movieId,
                                            viewModel = viewModel,
                                            onBackClick = { backStack.popSafely() },
                                            hazeState = hazeState,
                                        )
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CinePointBottomBar(
    selectedTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    hazeState: HazeState,
) {
    GlassBottomBar(hazeState = hazeState) {
        AppTab.entries.forEach { tab ->
            val isSelected = tab == selectedTab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(tab) },
                icon = {
                    Icon(
                        painter = painterResource(
                            if (isSelected) tab.selectedIconRes else tab.iconRes,
                        ),
                        contentDescription = stringResource(tab.labelRes),
                    )
                },
                label = { Text(stringResource(tab.labelRes)) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
private fun EmptyTabScreen(
    @StringRes titleRes: Int,
    @DrawableRes illustrationRes: Int,
    @StringRes messageRes: Int,
    hazeState: HazeState,
    bottomBar: @Composable () -> Unit,
) {
    GlassScreenBox(
        topBar = {
            GlassTopBar(
                title = {
                    Text(
                        text = stringResource(titleRes),
                        fontWeight = FontWeight.Bold,
                    )
                },
                hazeState = hazeState,
            )
        },
        bottomBar = bottomBar,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeHazeSource(state = hazeState, zIndex = 1f)
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(illustrationRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(200.dp),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(messageRes),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

private fun NavBackStack<NavKey>.popSafely() {
    if (size > 1) {
        removeAt(lastIndex)
    }
}
