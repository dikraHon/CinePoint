package com.app.cinepoint.core.data.local

import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.MoviePage

data class CachedMovie(
    val movie: Movie,
    val hasFullDetails: Boolean,
    val updatedAt: Long,
)

data class CachedMoviePage(
    val page: MoviePage,
    val updatedAt: Long,
)

interface MovieLocalDataSource {
    suspend fun getCachedMoviePage(key: String): CachedMoviePage?
    suspend fun saveMoviePage(
        key: String,
        page: MoviePage,
        replaceExisting: Boolean,
        updatedAt: Long,
    )
    suspend fun getCachedMovie(id: Long): CachedMovie?
    suspend fun saveMovieDetails(movie: Movie, updatedAt: Long)
}
