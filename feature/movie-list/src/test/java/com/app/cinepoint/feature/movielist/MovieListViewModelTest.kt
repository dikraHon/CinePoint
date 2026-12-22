package com.app.cinepoint.feature.movielist

import com.app.cinepoint.core.domain.repository.MovieRepository
import com.app.cinepoint.core.domain.usecase.GetMoviesUseCase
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
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovieListViewModelTest {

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
    fun `initial load populates movies and loadNextPage appends without duplicates`() = runTest {
        val repository = FakeMovieRepository(
            firstPage = Result.success(
                MoviePage(
                    movies = listOf(Movie(id = 1L, name = "A"), Movie(id = 2L, name = "B")),
                    limit = 2,
                    nextCursor = "cursor_2",
                    hasNext = true,
                ),
            ),
            secondPage = Result.success(
                MoviePage(
                    movies = listOf(Movie(id = 2L, name = "B"), Movie(id = 3L, name = "C")),
                    limit = 2,
                    nextCursor = null,
                    hasNext = false,
                ),
            ),
        )
        val viewModel = MovieListViewModel(GetMoviesUseCase(repository))
        advanceUntilIdle()

        val initialState = viewModel.uiState.value as MovieListUiState.Success
        assertEquals(listOf(1L, 2L), initialState.movies.map { it.id })
        assertTrue(initialState.hasNext)

        viewModel.loadNextPage()
        advanceUntilIdle()

        val nextState = viewModel.uiState.value as MovieListUiState.Success
        assertEquals(listOf(1L, 2L, 3L), nextState.movies.map { it.id })
        assertFalse(nextState.hasNext)
        assertFalse(nextState.isLoadingMore)
    }

    @Test
    fun `loadNextPage failure preserves loaded movies and sets hasLoadMoreError`() = runTest {
        val repository = FakeMovieRepository(
            firstPage = Result.success(
                MoviePage(
                    movies = listOf(Movie(id = 1L, name = "A")),
                    limit = 1,
                    nextCursor = "cursor_2",
                    hasNext = true,
                ),
            ),
            secondPage = Result.failure(RuntimeException("Quota exceeded")),
        )
        val viewModel = MovieListViewModel(GetMoviesUseCase(repository))
        advanceUntilIdle()

        viewModel.loadNextPage()
        advanceUntilIdle()

        val state = viewModel.uiState.value as MovieListUiState.Success
        assertEquals(listOf(1L), state.movies.map { it.id })
        assertTrue(state.hasLoadMoreError)
        assertEquals("Quota exceeded", state.loadMoreErrorMessage)
    }

    private class FakeMovieRepository(
        private val firstPage: Result<MoviePage>,
        private val secondPage: Result<MoviePage>,
    ) : MovieRepository {
        override suspend fun getMovies(
            limit: Int,
            nextCursor: String?,
            forceRefresh: Boolean,
        ): Result<MoviePage> = if (nextCursor == null) firstPage else secondPage

        override suspend fun getMovieById(id: Long, forceRefresh: Boolean): Result<Movie> =
            error("Not used")

        override suspend fun searchMovies(query: String, page: Int, limit: Int): Result<List<Movie>> =
            error("Not used")

        override suspend fun getRandomMovie(): Result<Movie> = error("Not used")

        override suspend fun getSimilarMovies(movieId: Long, limit: Int): Result<List<Movie>> =
            error("Not used")
    }
}
