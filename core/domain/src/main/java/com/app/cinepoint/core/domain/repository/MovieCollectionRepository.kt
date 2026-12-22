package com.app.cinepoint.core.domain.repository

import com.app.cinepoint.core.model.MovieCollectionPage

interface MovieCollectionRepository {
    suspend fun getMovieCollections(
        category: String? = null,
        nextCursor: String? = null,
        limit: Int = MovieRepository.DEFAULT_PAGE_LIMIT,
    ): Result<MovieCollectionPage>
}
