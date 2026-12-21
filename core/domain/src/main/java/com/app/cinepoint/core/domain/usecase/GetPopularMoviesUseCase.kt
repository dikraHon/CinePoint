package com.app.cinepoint.core.domain.usecase

import com.app.cinepoint.core.domain.repository.MovieRepository
import com.app.cinepoint.core.model.Movie
import javax.inject.Inject

class GetPopularMoviesUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(): Result<List<Movie>> {
        return repository.getMovies()
    }
}
