package com.app.cinepoint.feature.moviedetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.cinepoint.core.domain.usecase.GetMovieByIdUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class MovieDetailViewModel @Inject constructor(
    private val getMovieByIdUseCase: GetMovieByIdUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow<MovieDetailUiState>(MovieDetailUiState.Loading)
    val uiState: StateFlow<MovieDetailUiState> = _uiState.asStateFlow()

    private var currentMovieId: Long? = null
    private var loadJob: Job? = null

    fun loadMovieDetails(movieId: Long, forceRefresh: Boolean = false) {
        if (!forceRefresh && currentMovieId == movieId && _uiState.value is MovieDetailUiState.Success) {
            return
        }
        currentMovieId = movieId
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = MovieDetailUiState.Loading
            getMovieByIdUseCase(movieId)
                .onSuccess { movie ->
                    _uiState.value = MovieDetailUiState.Success(movie)
                }
                .onFailure { error ->
                    _uiState.value = MovieDetailUiState.Error(error.localizedMessage)
                }
        }
    }
}
