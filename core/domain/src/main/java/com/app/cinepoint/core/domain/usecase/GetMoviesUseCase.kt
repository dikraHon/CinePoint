package com.app.cinepoint.core.domain.usecase

import com.app.cinepoint.core.domain.repository.MovieRepository
import com.app.cinepoint.core.model.MoviePage
import javax.inject.Inject

class GetMoviesUseCase @Inject constructor(
    private val repository: MovieRepository,
) {
    suspend operator fun invoke(
        limit: Int = MovieRepository.DEFAULT_PAGE_LIMIT,
        nextCursor: String? = null,
        forceRefresh: Boolean = false,
    ): Result<MoviePage> {
        return repository.getMovies(
            limit = limit,
            nextCursor = nextCursor,
            forceRefresh = forceRefresh,
        )
    }
}
