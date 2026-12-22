package com.app.cinepoint.core.data.local

import androidx.room.withTransaction
import com.app.cinepoint.core.data.mapper.toDomain
import com.app.cinepoint.core.data.mapper.toEntity
import com.app.cinepoint.core.data.mapper.toMoviePage
import com.app.cinepoint.core.database.CinePointDatabase
import com.app.cinepoint.core.database.dao.MovieDao
import com.app.cinepoint.core.database.entity.PaginationStateEntity
import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.MoviePage
import javax.inject.Inject

class RoomMovieLocalDataSource @Inject constructor(
    private val database: CinePointDatabase,
    private val movieDao: MovieDao,
) : MovieLocalDataSource {

    override suspend fun getCachedMoviePage(key: String): CachedMoviePage? {
        val movies = movieDao.getOrderedMovies()
        if (movies.isEmpty()) return null
        val pagination = movieDao.getPaginationState(key) ?: return null
        return CachedMoviePage(
            page = movies.toMoviePage(pagination),
            updatedAt = pagination.updatedAt,
        )
    }

    override suspend fun saveMoviePage(
        key: String,
        page: MoviePage,
        replaceExisting: Boolean,
        updatedAt: Long,
    ) {
        database.withTransaction {
            if (replaceExisting) {
                movieDao.clearListOrder()
            }
            val startOrder = if (replaceExisting) 0 else movieDao.getMaxOrderIndex() + 1
            val existingById = if (page.movies.isEmpty()) {
                emptyMap()
            } else {
                movieDao.getMoviesByIds(page.movies.map { it.id }).associateBy { it.id }
            }

            val entities = page.movies.mapIndexed { index, movie ->
                val existing = existingById[movie.id]
                val orderIndex = if (replaceExisting) {
                    startOrder + index
                } else {
                    existing?.orderIndex ?: (startOrder + index)
                }
                // Preserve already-fetched full details if list item has less data.
                if (existing != null && existing.hasFullDetails) {
                    existing.copy(orderIndex = orderIndex)
                } else {
                    movie.toEntity(
                        orderIndex = orderIndex,
                        hasFullDetails = existing?.hasFullDetails ?: false,
                        updatedAt = updatedAt,
                    )
                }
            }

            if (entities.isNotEmpty()) {
                movieDao.upsertMovies(entities)
            }

            movieDao.upsertPaginationState(
                PaginationStateEntity(
                    key = key,
                    nextCursor = page.nextCursor,
                    prevCursor = page.prevCursor,
                    hasNext = page.hasNext,
                    hasPrev = page.hasPrev,
                    limit = page.limit,
                    total = page.total,
                    updatedAt = updatedAt,
                ),
            )
        }
    }

    override suspend fun getCachedMovie(id: Long): CachedMovie? {
        val entity = movieDao.getMovieById(id) ?: return null
        return CachedMovie(
            movie = entity.toDomain(),
            hasFullDetails = entity.hasFullDetails,
            updatedAt = entity.updatedAt,
        )
    }

    override suspend fun saveMovieDetails(movie: Movie, updatedAt: Long) {
        database.withTransaction {
            val existingOrder = movieDao.getMovieById(movie.id)?.orderIndex
            movieDao.upsertMovie(
                movie.toEntity(
                    orderIndex = existingOrder,
                    hasFullDetails = true,
                    updatedAt = updatedAt,
                ),
            )
        }
    }
}
