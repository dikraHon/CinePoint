package com.app.cinepoint.core.data.mapper

import com.app.cinepoint.core.database.entity.MovieEntity
import com.app.cinepoint.core.database.entity.PaginationStateEntity
import com.app.cinepoint.core.model.Country
import com.app.cinepoint.core.model.Genre
import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.MoviePage
import com.app.cinepoint.core.model.Rating

fun MovieEntity.toDomain(): Movie = Movie(
    id = id,
    name = name,
    alternativeName = alternativeName,
    enName = enName,
    year = year,
    description = description,
    shortDescription = shortDescription,
    movieLength = movieLength,
    rating = Rating(
        kp = ratingKp,
        imdb = ratingImdb,
        tmdb = ratingTmdb,
        filmCritics = ratingFilmCritics,
        russianFilmCritics = ratingRussianFilmCritics,
        await = ratingAwait,
    ),
    posterUrl = posterUrl,
    posterPreviewUrl = posterPreviewUrl,
    backdropUrl = backdropUrl,
    genres = genres.map(::Genre),
    countries = countries.map(::Country),
    type = type,
)

fun Movie.toEntity(
    orderIndex: Int? = null,
    hasFullDetails: Boolean = false,
    updatedAt: Long = 0L,
): MovieEntity = MovieEntity(
    id = id,
    name = name,
    alternativeName = alternativeName,
    enName = enName,
    year = year,
    description = description,
    shortDescription = shortDescription,
    movieLength = movieLength,
    ratingKp = rating.kp,
    ratingImdb = rating.imdb,
    ratingTmdb = rating.tmdb,
    ratingFilmCritics = rating.filmCritics,
    ratingRussianFilmCritics = rating.russianFilmCritics,
    ratingAwait = rating.await,
    posterUrl = posterUrl,
    posterPreviewUrl = posterPreviewUrl,
    backdropUrl = backdropUrl,
    genres = genres.map { it.name },
    countries = countries.map { it.name },
    type = type,
    orderIndex = orderIndex,
    hasFullDetails = hasFullDetails,
    updatedAt = updatedAt,
)

fun List<MovieEntity>.toMoviePage(pagination: PaginationStateEntity?): MoviePage = MoviePage(
    movies = map { it.toDomain() },
    limit = pagination?.limit ?: size,
    nextCursor = pagination?.nextCursor,
    prevCursor = pagination?.prevCursor,
    hasNext = pagination?.hasNext ?: false,
    hasPrev = pagination?.hasPrev ?: false,
    total = pagination?.total,
)
