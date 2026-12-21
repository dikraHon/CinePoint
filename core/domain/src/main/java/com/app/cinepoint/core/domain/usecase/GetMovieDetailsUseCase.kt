package com.app.cinepoint.core.domain.usecase

import com.app.cinepoint.core.domain.repository.MovieRepository
import com.app.cinepoint.core.model.Movie
import javax.inject.Inject

class GetMovieDetailsUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(movieId: Long): Result<Movie> {
        return repository.getMovieById(movieId)
    }
}
