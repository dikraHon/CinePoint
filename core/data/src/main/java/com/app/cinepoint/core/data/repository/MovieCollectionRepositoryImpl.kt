package com.app.cinepoint.core.data.repository

import com.app.cinepoint.core.data.mapper.toDomain
import com.app.cinepoint.core.data.util.runSuspendCatching
import com.app.cinepoint.core.domain.repository.MovieCollectionRepository
import com.app.cinepoint.core.model.MovieCollectionPage
import com.app.cinepoint.core.network.api.MovieApiService
import javax.inject.Inject

class MovieCollectionRepositoryImpl @Inject constructor(
    private val apiService: MovieApiService,
) : MovieCollectionRepository {

    override suspend fun getMovieCollections(
        category: String?,
        nextCursor: String?,
        limit: Int,
    ): Result<MovieCollectionPage> = runSuspendCatching {
        apiService.getMovieCollections(
            category = category,
            next = nextCursor,
            limit = limit,
        ).toDomain()
    }
}
