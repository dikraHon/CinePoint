package com.app.cinepoint.core.domain.repository

import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.MovieCollectionPage
import com.app.cinepoint.core.model.TokenInfo

interface MovieRepository {
    suspend fun getMovies(page: Int = 1): Result<List<Movie>>
    suspend fun getMovieById(id: Long): Result<Movie>
    suspend fun searchMovies(query: String, page: Int = 1): Result<List<Movie>>
    suspend fun getRandomMovie(): Result<Movie>
    suspend fun getTokenInfo(): Result<TokenInfo>
    suspend fun getMovieCollections(
        category: String? = null,
        nextCursor: String? = null,
        limit: Int = 10
    ): Result<MovieCollectionPage>
    suspend fun getSimilarMovies(movieId: Long): Result<List<Movie>>
}
