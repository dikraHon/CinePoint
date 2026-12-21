package com.app.cinepoint.core.data.repository

import com.app.cinepoint.core.domain.repository.MovieRepository
import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.MovieCollectionPage
import com.app.cinepoint.core.model.TokenInfo
import com.app.cinepoint.core.network.api.MovieApiService
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val apiService: MovieApiService
) : MovieRepository {

    override suspend fun getMovies(page: Int): Result<List<Movie>> {
        return runCatching {
            apiService.getMovies(page = page).docs
        }
    }

    override suspend fun getMovieById(id: Long): Result<Movie> {
        return runCatching {
            apiService.getMovieById(id)
        }
    }

    override suspend fun searchMovies(query: String, page: Int): Result<List<Movie>> {
        return runCatching {
            apiService.searchMovies(query = query, page = page).docs
        }
    }

    override suspend fun getRandomMovie(): Result<Movie> {
        return runCatching {
            apiService.getRandomMovie()
        }
    }

    override suspend fun getTokenInfo(): Result<TokenInfo> {
        return runCatching {
            apiService.getTokenInfo()
        }
    }

    override suspend fun getMovieCollections(
        category: String?,
        nextCursor: String?,
        limit: Int
    ): Result<MovieCollectionPage> {
        return runCatching {
            val response = apiService.getMovieCollections(category = category, next = nextCursor, limit = limit)
            MovieCollectionPage(
                collections = response.docs,
                limit = response.limit,
                next = response.pages.toString(),
                total = response.total,
                hasNext = response.page < response.pages
            )
        }
    }

    override suspend fun getSimilarMovies(movieId: Long): Result<List<Movie>> {
        return runCatching {
            apiService.getMovies(limit = 5).docs
        }
    }
}
