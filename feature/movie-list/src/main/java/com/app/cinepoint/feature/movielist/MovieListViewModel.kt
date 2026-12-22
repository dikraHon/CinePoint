package com.app.cinepoint.feature.movielist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.cinepoint.core.domain.usecase.GetMoviesUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

class MovieListViewModel @Inject constructor(
    private val getMoviesUseCase: GetMoviesUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MovieListUiState>(MovieListUiState.Loading)
    val uiState: StateFlow<MovieListUiState> = _uiState.asStateFlow()

    private var nextCursor: String? = null
    private var loadJob: Job? = null

    init {
        loadMovies(forceRefresh = false)
    }

    fun loadMovies(forceRefresh: Boolean = false) {
        loadJob?.cancel()
        nextCursor = null
        loadJob = viewModelScope.launch {
            _uiState.value = MovieListUiState.Loading
            getMoviesUseCase(nextCursor = null, forceRefresh = forceRefresh)
                .onSuccess { page ->
                    nextCursor = page.nextCursor
                    _uiState.value = MovieListUiState.Success(
                        movies = page.movies,
                        hasNext = page.hasNext && !page.nextCursor.isNullOrBlank(),
                    )
                }
                .onFailure { error ->
                    _uiState.value = MovieListUiState.Error(error.localizedMessage)
                }
        }
    }

    fun loadNextPage() {
        val current = _uiState.value as? MovieListUiState.Success ?: return
        val cursor = nextCursor
        if (!current.hasNext || current.isLoadingMore || cursor.isNullOrBlank()) return

        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { state ->
                if (state is MovieListUiState.Success) {
                    state.copy(
                        isLoadingMore = true,
                        hasLoadMoreError = false,
                        loadMoreErrorMessage = null,
                    )
                } else {
                    state
                }
            }
            getMoviesUseCase(nextCursor = cursor)
                .onSuccess { page ->
                    nextCursor = page.nextCursor
                    _uiState.update { state ->
                        if (state is MovieListUiState.Success) {
                            state.copy(
                                movies = (state.movies + page.movies).distinctBy { it.id },
                                hasNext = page.hasNext && !page.nextCursor.isNullOrBlank(),
                                isLoadingMore = false,
                                hasLoadMoreError = false,
                                loadMoreErrorMessage = null,
                            )
                        } else {
                            state
                        }
                    }
                }
                .onFailure { error ->
                    _uiState.update { state ->
                        if (state is MovieListUiState.Success) {
                            state.copy(
                                isLoadingMore = false,
                                hasLoadMoreError = true,
                                loadMoreErrorMessage = error.localizedMessage,
                            )
                        } else {
                            state
                        }
                    }
                }
        }
    }
}
