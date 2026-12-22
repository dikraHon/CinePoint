package com.app.cinepoint.core.data.repository

import com.app.cinepoint.core.data.local.CachedMovie
import com.app.cinepoint.core.data.local.CachedMoviePage
import com.app.cinepoint.core.data.local.MovieLocalDataSource
import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.MoviePage
import com.app.cinepoint.core.network.api.MovieApiService
import com.app.cinepoint.core.network.model.MovieCollectionResponseDto
import com.app.cinepoint.core.network.model.MovieDto
import com.app.cinepoint.core.network.model.MovieResponseDto
import com.app.cinepoint.core.network.model.TokenInfoDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MovieRepositoryImplCacheTest {

    @Test
    fun `getMovies returns fresh cache without calling api`() = runTest {
        val fakeApi = FakeMovieApiService()
        val fakeLocal = FakeMovieLocalDataSource().apply {
            cachedPage = CachedMoviePage(
                page = MoviePage(
                    movies = listOf(Movie(id = 1L, name = "Cached Movie")),
                    limit = 10,
                    nextCursor = "cursor_2",
                    hasNext = true,
                ),
                updatedAt = 1_000L,
            )
        }
        val repo = MovieRepositoryImpl(fakeApi, fakeLocal) { 2_000L }

        val result = repo.getMovies(limit = 10, nextCursor = null)

        assertTrue(result.isSuccess)
        assertEquals(0, fakeApi.getMoviesCalls)
        assertEquals("Cached Movie", result.getOrThrow().movies.single().name)
        assertEquals("cursor_2", result.getOrThrow().nextCursor)
    }

    @Test
    fun `getMovies refreshes stale cache from api and saves result`() = runTest {
        val fakeApi = FakeMovieApiService(
            moviesResponse = MovieResponseDto(
                docs = listOf(MovieDto(id = 2L, name = "Fresh Movie")),
                limit = 10,
                next = "cursor_next",
                hasNext = true,
            ),
        )
        val fakeLocal = FakeMovieLocalDataSource().apply {
            cachedPage = CachedMoviePage(
                page = MoviePage(movies = listOf(Movie(id = 1L, name = "Old Movie"))),
                updatedAt = 1_000L,
            )
        }
        val now = 1_000L + MovieRepositoryImpl.MOVIES_CACHE_TTL_MS + 1L
        val repo = MovieRepositoryImpl(fakeApi, fakeLocal) { now }

        val result = repo.getMovies(limit = 10, nextCursor = null)

        assertTrue(result.isSuccess)
        assertEquals(1, fakeApi.getMoviesCalls)
        assertEquals("Fresh Movie", result.getOrThrow().movies.single().name)
        assertTrue(fakeLocal.lastReplaceExisting == true)
    }

    @Test
    fun `getMovies falls back to stale cache on network error`() = runTest {
        val fakeApi = FakeMovieApiService(moviesError = IOException("offline"))
        val fakeLocal = FakeMovieLocalDataSource().apply {
            cachedPage = CachedMoviePage(
                page = MoviePage(movies = listOf(Movie(id = 1L, name = "Stale Offline Movie"))),
                updatedAt = 1_000L,
            )
        }
        val now = 1_000L + MovieRepositoryImpl.MOVIES_CACHE_TTL_MS + 10_000L
        val repo = MovieRepositoryImpl(fakeApi, fakeLocal) { now }

        val result = repo.getMovies(limit = 10, nextCursor = null)

        assertTrue(result.isSuccess)
        assertEquals("Stale Offline Movie", result.getOrThrow().movies.single().name)
    }

    @Test
    fun `getMovieById skips api when full details are fresh in cache`() = runTest {
        val fakeApi = FakeMovieApiService()
        val fakeLocal = FakeMovieLocalDataSource().apply {
            moviesById[42L] = CachedMovie(
                movie = Movie(id = 42L, name = "Cached Detail", description = "Full"),
                hasFullDetails = true,
                updatedAt = 1_000L,
            )
        }
        val repo = MovieRepositoryImpl(fakeApi, fakeLocal) { 5_000L }

        val result = repo.getMovieById(42L)

        assertTrue(result.isSuccess)
        assertEquals(0, fakeApi.getMovieByIdCalls)
        assertEquals("Cached Detail", result.getOrThrow().name)
    }

    @Test
    fun `getMovieById fetches api when only summary is cached`() = runTest {
        val fakeApi = FakeMovieApiService(
            movieByIdResponse = MovieDto(id = 42L, name = "Detailed", description = "Full text"),
        )
        val fakeLocal = FakeMovieLocalDataSource().apply {
            moviesById[42L] = CachedMovie(
                movie = Movie(id = 42L, name = "Summary"),
                hasFullDetails = false,
                updatedAt = 1_000L,
            )
        }
        val repo = MovieRepositoryImpl(fakeApi, fakeLocal) { 2_000L }

        val result = repo.getMovieById(42L)

        assertTrue(result.isSuccess)
        assertEquals(1, fakeApi.getMovieByIdCalls)
        assertEquals("Full text", result.getOrThrow().description)
        assertTrue(fakeLocal.moviesById[42L]?.hasFullDetails == true)
    }

    @Test
    fun `getMovieById falls back to cached summary when offline`() = runTest {
        val fakeApi = FakeMovieApiService(movieByIdError = IOException("no internet"))
        val fakeLocal = FakeMovieLocalDataSource().apply {
            moviesById[42L] = CachedMovie(
                movie = Movie(id = 42L, name = "Cached Summary"),
                hasFullDetails = false,
                updatedAt = 1_000L,
            )
        }
        val repo = MovieRepositoryImpl(fakeApi, fakeLocal) { 2_000L }

        val result = repo.getMovieById(42L)

        assertTrue(result.isSuccess)
        assertEquals("Cached Summary", result.getOrThrow().name)
    }

    private class FakeMovieLocalDataSource : MovieLocalDataSource {
        var cachedPage: CachedMoviePage? = null
        var lastReplaceExisting: Boolean? = null
        val moviesById = mutableMapOf<Long, CachedMovie>()

        override suspend fun getCachedMoviePage(key: String): CachedMoviePage? = cachedPage

        override suspend fun saveMoviePage(
            key: String,
            page: MoviePage,
            replaceExisting: Boolean,
            updatedAt: Long,
        ) {
            lastReplaceExisting = replaceExisting
            cachedPage = CachedMoviePage(page = page, updatedAt = updatedAt)
        }

        override suspend fun getCachedMovie(id: Long): CachedMovie? = moviesById[id]

        override suspend fun saveMovieDetails(movie: Movie, updatedAt: Long) {
            moviesById[movie.id] = CachedMovie(
                movie = movie,
                hasFullDetails = true,
                updatedAt = updatedAt,
            )
        }
    }

    private class FakeMovieApiService(
        private val moviesResponse: MovieResponseDto = MovieResponseDto(),
        private val moviesError: Throwable? = null,
        private val movieByIdResponse: MovieDto = MovieDto(id = 0L),
        private val movieByIdError: Throwable? = null,
    ) : MovieApiService {
        var getMoviesCalls = 0
        var getMovieByIdCalls = 0

        override suspend fun getMovies(
            limit: Int,
            next: String?,
            prev: String?,
            selectFields: List<String>?,
            notNullFields: List<String>?,
            similarMovieIds: List<String>?,
            sortField: List<String>?,
            sortType: List<String>?,
            withCount: Boolean,
        ): MovieResponseDto {
            getMoviesCalls++
            moviesError?.let { throw it }
            return moviesResponse
        }

        override suspend fun getMovieById(id: Long): MovieDto {
            getMovieByIdCalls++
            movieByIdError?.let { throw it }
            return movieByIdResponse
        }

        override suspend fun searchMovies(query: String, page: Int, limit: Int): MovieResponseDto =
            error("Not used")

        override suspend fun getRandomMovie(): MovieDto = error("Not used")

        override suspend fun getTokenInfo(): TokenInfoDto = error("Not used")

        override suspend fun getMovieCollections(
            category: String?,
            next: String?,
            limit: Int,
            notNullFields: List<String>?,
        ): MovieCollectionResponseDto = error("Not used")
    }
}
