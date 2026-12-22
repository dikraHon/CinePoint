package com.app.cinepoint.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.app.cinepoint.core.database.entity.MovieEntity
import com.app.cinepoint.core.database.entity.PaginationStateEntity

@Dao
interface MovieDao {

    @Query("SELECT * FROM movies WHERE order_index IS NOT NULL ORDER BY order_index ASC")
    suspend fun getOrderedMovies(): List<MovieEntity>

    @Query("SELECT * FROM movies WHERE id = :id LIMIT 1")
    suspend fun getMovieById(id: Long): MovieEntity?

    @Query("SELECT * FROM movies WHERE id IN (:ids)")
    suspend fun getMoviesByIds(ids: List<Long>): List<MovieEntity>

    @Query("SELECT COALESCE(MAX(order_index), -1) FROM movies")
    suspend fun getMaxOrderIndex(): Int

    @Upsert
    suspend fun upsertMovies(movies: List<MovieEntity>)

    @Upsert
    suspend fun upsertMovie(movie: MovieEntity)

    @Query("UPDATE movies SET order_index = NULL WHERE order_index IS NOT NULL")
    suspend fun clearListOrder()

    @Query("SELECT * FROM pagination_state WHERE `key` = :key LIMIT 1")
    suspend fun getPaginationState(key: String): PaginationStateEntity?

    @Upsert
    suspend fun upsertPaginationState(state: PaginationStateEntity)
}
