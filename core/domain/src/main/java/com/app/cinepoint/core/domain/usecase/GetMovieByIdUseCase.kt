package com.app.cinepoint.core.domain.usecase

import com.app.cinepoint.core.domain.repository.MovieRepository
import com.app.cinepoint.core.model.Movie
import javax.inject.Inject

class GetMovieByIdUseCase @Inject constructor(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(
        id: Long,
        forceRefresh: Boolean = false,
    ): Result<Movie> {
        return repository.getMovieById(
            id = id,
            forceRefresh = forceRefresh,
        )
    }
}
