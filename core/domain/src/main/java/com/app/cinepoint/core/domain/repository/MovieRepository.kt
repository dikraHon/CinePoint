package com.app.cinepoint.core.domain.repository

import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.MoviePage

interface MovieRepository {
    suspend fun getMovies(
        limit: Int = DEFAULT_PAGE_LIMIT,
        nextCursor: String? = null,
        forceRefresh: Boolean = false,
    ): Result<MoviePage>

    suspend fun getMovieById(
        id: Long,
        forceRefresh: Boolean = false,
    ): Result<Movie>

    suspend fun searchMovies(
        query: String,
        page: Int = 1,
        limit: Int = DEFAULT_PAGE_LIMIT,
    ): Result<List<Movie>>

    suspend fun getRandomMovie(): Result<Movie>

    suspend fun getSimilarMovies(
        movieId: Long,
        limit: Int = DEFAULT_SIMILAR_LIMIT,
    ): Result<List<Movie>>

    companion object {
        const val DEFAULT_PAGE_LIMIT = 10
        const val DEFAULT_SIMILAR_LIMIT = 5
    }
}
