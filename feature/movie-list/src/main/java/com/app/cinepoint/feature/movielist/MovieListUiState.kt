package com.app.cinepoint.feature.movielist

import com.app.cinepoint.core.model.Movie

sealed interface MovieListUiState {
    object Loading : MovieListUiState
    data class Success(val movies: List<Movie>) : MovieListUiState
    data class Error(val message: String) : MovieListUiState
}
