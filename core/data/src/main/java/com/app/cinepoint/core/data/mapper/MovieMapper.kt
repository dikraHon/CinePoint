package com.app.cinepoint.core.data.mapper

import com.app.cinepoint.core.model.Country
import com.app.cinepoint.core.model.Genre
import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.MovieCollection
import com.app.cinepoint.core.model.MovieCollectionPage
import com.app.cinepoint.core.model.MoviePage
import com.app.cinepoint.core.model.Rating
import com.app.cinepoint.core.model.TokenInfo
import com.app.cinepoint.core.network.model.MovieCollectionDto
import com.app.cinepoint.core.network.model.MovieCollectionResponseDto
import com.app.cinepoint.core.network.model.MovieDto
import com.app.cinepoint.core.network.model.MovieResponseDto
import com.app.cinepoint.core.network.model.RatingDto
import com.app.cinepoint.core.network.model.TokenInfoDto

fun MovieDto.toDomain(): Movie = Movie(
    id = id,
    name = name.orEmpty(),
    alternativeName = alternativeName.orEmpty(),
    enName = enName.orEmpty(),
    year = year ?: 0,
    description = description.orEmpty(),
    shortDescription = shortDescription.orEmpty(),
    movieLength = movieLength ?: 0,
    rating = rating?.toDomain() ?: Rating(),
    posterUrl = poster?.url.orEmpty(),
    posterPreviewUrl = poster?.previewUrl.orEmpty(),
    backdropUrl = backdrop?.url.orEmpty(),
    genres = genres.orEmpty().mapNotNull { item ->
        item.name?.takeIf { it.isNotBlank() }?.let(::Genre)
    },
    countries = countries.orEmpty().mapNotNull { item ->
        item.name?.takeIf { it.isNotBlank() }?.let(::Country)
    },
    type = type.orEmpty(),
)

fun RatingDto.toDomain(): Rating = Rating(
    kp = kp ?: 0.0,
    imdb = imdb ?: 0.0,
    tmdb = tmdb ?: 0.0,
    filmCritics = filmCritics ?: 0.0,
    russianFilmCritics = russianFilmCritics ?: 0.0,
    await = await ?: 0.0,
)

fun MovieResponseDto.toDomain(): MoviePage = MoviePage(
    movies = docs.map { it.toDomain() },
    limit = limit ?: docs.size,
    nextCursor = next,
    prevCursor = prev,
    hasNext = hasNext ?: !next.isNullOrBlank(),
    hasPrev = hasPrev ?: !prev.isNullOrBlank(),
    total = total,
)

fun MovieCollectionDto.toDomain(): MovieCollection = MovieCollection(
    category = category.orEmpty(),
    slug = slug.orEmpty(),
    moviesCount = moviesCount ?: 0,
    coverUrl = cover?.url.orEmpty(),
    coverPreviewUrl = cover?.previewUrl.orEmpty(),
    name = name.orEmpty(),
    updatedAt = updatedAt.orEmpty(),
    createdAt = createdAt.orEmpty(),
)

fun MovieCollectionResponseDto.toDomain(): MovieCollectionPage = MovieCollectionPage(
    collections = docs.map { it.toDomain() },
    limit = limit ?: docs.size,
    nextCursor = next,
    prevCursor = prev,
    hasNext = hasNext ?: !next.isNullOrBlank(),
    hasPrev = hasPrev ?: !prev.isNullOrBlank(),
    total = total,
)

fun TokenInfoDto.toDomain(): TokenInfo = TokenInfo(
    requestsLimit = requestsLimit ?: 0,
    requestsUsed = requestsUsed ?: 0,
    requestsRemaining = requestsRemaining ?: 0,
    ttl = ttl ?: 0,
    resetAt = resetAt.orEmpty(),
)
