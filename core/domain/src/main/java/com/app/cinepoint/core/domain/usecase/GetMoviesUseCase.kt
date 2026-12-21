package com.app.cinepoint.core.domain.usecase

import com.app.cinepoint.core.domain.repository.MovieRepository
import com.app.cinepoint.core.model.Movie
import javax.inject.Inject

class GetMoviesUseCase @Inject constructor(
    private val repository: MovieRepository
) {
    suspend operator fun invoke(page: Int = 1): Result<List<Movie>> {
        return repository.getMovies(page)
    }
}
