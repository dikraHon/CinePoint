package com.app.cinepoint.feature.moviedetail

import com.app.cinepoint.core.model.Movie

sealed interface MovieDetailUiState {
    object Loading : MovieDetailUiState
    data class Success(val movie: Movie) : MovieDetailUiState
    data class Error(val message: String) : MovieDetailUiState
}
