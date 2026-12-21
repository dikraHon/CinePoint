package com.app.cinepoint.feature.movielist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.cinepoint.core.domain.usecase.GetMoviesUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class MovieListViewModel @Inject constructor(
    private val getMoviesUseCase: GetMoviesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<MovieListUiState>(MovieListUiState.Loading)
    val uiState: StateFlow<MovieListUiState> = _uiState.asStateFlow()

    init {
        loadMovies()
    }

    fun loadMovies() {
        viewModelScope.launch {
            _uiState.value = MovieListUiState.Loading
            getMoviesUseCase(1)
                .onSuccess { movies ->
                    _uiState.value = MovieListUiState.Success(movies)
                }
                .onFailure { error ->
                    _uiState.value = MovieListUiState.Error(error.localizedMessage ?: "Unknown Error")
                }
        }
    }
}
