package com.app.cinepoint.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    @ColumnInfo(name = "alternative_name")
    val alternativeName: String,
    @ColumnInfo(name = "en_name")
    val enName: String,
    val year: Int,
    val description: String,
    @ColumnInfo(name = "short_description")
    val shortDescription: String,
    @ColumnInfo(name = "movie_length")
    val movieLength: Int,
    @ColumnInfo(name = "rating_kp")
    val ratingKp: Double,
    @ColumnInfo(name = "rating_imdb")
    val ratingImdb: Double,
    @ColumnInfo(name = "rating_tmdb")
    val ratingTmdb: Double,
    @ColumnInfo(name = "rating_film_critics")
    val ratingFilmCritics: Double,
    @ColumnInfo(name = "rating_russian_film_critics")
    val ratingRussianFilmCritics: Double,
    @ColumnInfo(name = "rating_await")
    val ratingAwait: Double,
    @ColumnInfo(name = "poster_url")
    val posterUrl: String,
    @ColumnInfo(name = "poster_preview_url")
    val posterPreviewUrl: String,
    @ColumnInfo(name = "backdrop_url")
    val backdropUrl: String,
    val genres: List<String>,
    val countries: List<String>,
    val type: String,
    @ColumnInfo(name = "order_index")
    val orderIndex: Int? = null,
    @ColumnInfo(name = "has_full_details")
    val hasFullDetails: Boolean = false,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long = 0L,
)
