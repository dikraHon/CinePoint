package com.app.cinepoint.core.data.repository

import com.app.cinepoint.core.data.local.MovieLocalDataSource
import com.app.cinepoint.core.data.mapper.toDomain
import com.app.cinepoint.core.data.util.TimeProvider
import com.app.cinepoint.core.data.util.runSuspendCatching
import com.app.cinepoint.core.domain.repository.MovieRepository
import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.MoviePage
import com.app.cinepoint.core.network.api.MovieApiService
import javax.inject.Inject

class MovieRepositoryImpl @Inject constructor(
    private val apiService: MovieApiService,
    private val localDataSource: MovieLocalDataSource,
    private val timeProvider: TimeProvider,
) : MovieRepository {

    override suspend fun getMovies(
        limit: Int,
        nextCursor: String?,
        forceRefresh: Boolean,
    ): Result<MoviePage> {
        val now = timeProvider.nowMillis()

        if (nextCursor == null) {
            val cached = localDataSource.getCachedMoviePage(MOVIES_CACHE_KEY)
            if (cached != null && !forceRefresh && isFresh(cached.updatedAt, now, MOVIES_CACHE_TTL_MS)) {
                return Result.success(cached.page)
            }

            val remoteResult = runSuspendCatching {
                apiService.getMovies(limit = limit, next = null).toDomain()
            }

            return remoteResult.fold(
                onSuccess = { page ->
                    localDataSource.saveMoviePage(
                        key = MOVIES_CACHE_KEY,
                        page = page,
                        replaceExisting = true,
                        updatedAt = now,
                    )
                    Result.success(page)
                },
                onFailure = { error ->
                    if (cached != null) {
                        Result.success(cached.page)
                    } else {
                        Result.failure(error)
                    }
                },
            )
        }

        return runSuspendCatching {
            val page = apiService.getMovies(limit = limit, next = nextCursor).toDomain()
            localDataSource.saveMoviePage(
                key = MOVIES_CACHE_KEY,
                page = page,
                replaceExisting = false,
                updatedAt = now,
            )
            page
        }
    }

    override suspend fun getMovieById(
        id: Long,
        forceRefresh: Boolean,
    ): Result<Movie> {
        val now = timeProvider.nowMillis()
        val cached = localDataSource.getCachedMovie(id)

        if (
            cached != null &&
            cached.hasFullDetails &&
            !forceRefresh &&
            isFresh(cached.updatedAt, now, DETAILS_CACHE_TTL_MS)
        ) {
            return Result.success(cached.movie)
        }

        val remoteResult = runSuspendCatching {
            apiService.getMovieById(id).toDomain()
        }

        return remoteResult.fold(
            onSuccess = { movie ->
                localDataSource.saveMovieDetails(movie = movie, updatedAt = now)
                Result.success(movie)
            },
            onFailure = { error ->
                if (cached != null) {
                    Result.success(cached.movie)
                } else {
                    Result.failure(error)
                }
            },
        )
    }

    override suspend fun searchMovies(
        query: String,
        page: Int,
        limit: Int,
    ): Result<List<Movie>> = runSuspendCatching {
        apiService.searchMovies(
            query = query,
            page = page,
            limit = limit,
        ).docs.map { it.toDomain() }
    }

    override suspend fun getRandomMovie(): Result<Movie> = runSuspendCatching {
        val movie = apiService.getRandomMovie().toDomain()
        localDataSource.saveMovieDetails(movie = movie, updatedAt = timeProvider.nowMillis())
        movie
    }

    override suspend fun getSimilarMovies(
        movieId: Long,
        limit: Int,
    ): Result<List<Movie>> = runSuspendCatching {
        apiService.getMovies(
            limit = limit,
            similarMovieIds = listOf(movieId.toString()),
        ).docs.map { it.toDomain() }
    }

    private fun isFresh(updatedAt: Long, now: Long, ttlMs: Long): Boolean {
        return updatedAt > 0L && (now - updatedAt) in 0L..ttlMs
    }

    companion object {
        const val MOVIES_CACHE_KEY = "popular_movies"
        const val MOVIES_CACHE_TTL_MS = 6 * 60 * 60 * 1000L // 6 hours
        const val DETAILS_CACHE_TTL_MS = 24 * 60 * 60 * 1000L // 24 hours
    }
}
