package com.app.cinepoint.feature.moviedetail

import com.app.cinepoint.core.domain.repository.MovieRepository
import com.app.cinepoint.core.domain.usecase.GetMovieByIdUseCase
import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.MoviePage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovieDetailViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `loadMovieDetails skips duplicate request when same movie is already loaded`() = runTest {
        val repository = FakeDetailRepository()
        val viewModel = MovieDetailViewModel(GetMovieByIdUseCase(repository))

        viewModel.loadMovieDetails(10L)
        advanceUntilIdle()
        viewModel.loadMovieDetails(10L)
        advanceUntilIdle()

        assertEquals(1, repository.calls)
        val state = viewModel.uiState.value as MovieDetailUiState.Success
        assertEquals(10L, state.movie.id)
    }

    @Test
    fun `loadMovieDetails with forceRefresh triggers new request`() = runTest {
        val repository = FakeDetailRepository()
        val viewModel = MovieDetailViewModel(GetMovieByIdUseCase(repository))

        viewModel.loadMovieDetails(10L)
        advanceUntilIdle()
        viewModel.loadMovieDetails(10L, forceRefresh = true)
        advanceUntilIdle()

        assertEquals(2, repository.calls)
    }

    @Test
    fun `loadMovieDetails emits error state on failure`() = runTest {
        val repository = FakeDetailRepository(error = RuntimeException("Network error"))
        val viewModel = MovieDetailViewModel(GetMovieByIdUseCase(repository))

        viewModel.loadMovieDetails(10L)
        advanceUntilIdle()

        val state = viewModel.uiState.value as MovieDetailUiState.Error
        assertEquals("Network error", state.message)
    }

    private class FakeDetailRepository(
        private val error: Throwable? = null,
    ) : MovieRepository {
        var calls = 0

        override suspend fun getMovieById(id: Long, forceRefresh: Boolean): Result<Movie> {
            calls++
            return if (error != null) {
                Result.failure(error)
            } else {
                Result.success(Movie(id = id, name = "Movie $id"))
            }
        }

        override suspend fun getMovies(
            limit: Int,
            nextCursor: String?,
            forceRefresh: Boolean,
        ): Result<MoviePage> = error("Not used")

        override suspend fun searchMovies(query: String, page: Int, limit: Int): Result<List<Movie>> =
            error("Not used")

        override suspend fun getRandomMovie(): Result<Movie> = error("Not used")

        override suspend fun getSimilarMovies(movieId: Long, limit: Int): Result<List<Movie>> =
            error("Not used")
    }
}
