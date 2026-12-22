package com.app.cinepoint.feature.movielist

import com.app.cinepoint.core.model.Movie

sealed interface MovieListUiState {
    data object Loading : MovieListUiState
    data class Success(
        val movies: List<Movie>,
        val hasNext: Boolean = false,
        val isLoadingMore: Boolean = false,
        val hasLoadMoreError: Boolean = false,
        val loadMoreErrorMessage: String? = null,
    ) : MovieListUiState
    data class Error(val message: String?) : MovieListUiState
}
