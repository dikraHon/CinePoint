package com.app.cinepoint.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Movie(
    val id: Long,
    val name: String = "",
    val alternativeName: String = "",
    val enName: String = "",
    val year: Int = 0,
    val description: String = "",
    val shortDescription: String = "",
    val movieLength: Int = 0,
    val rating: Rating = Rating(),
    val posterUrl: String = "",
    val posterPreviewUrl: String = "",
    val backdropUrl: String = "",
    val genres: List<Genre> = emptyList(),
    val countries: List<Country> = emptyList(),
    val type: String = ""
)

@Serializable
data class Rating(
    val kp: Double = 0.0,
    val imdb: Double = 0.0,
    val tmdb: Double = 0.0,
    val filmCritics: Double = 0.0,
    val russianFilmCritics: Double = 0.0,
    val await: Double = 0.0
)

@Serializable
data class Genre(
    val name: String = ""
)

@Serializable
data class Country(
    val name: String = ""
)

@Serializable
data class TokenInfo(
    val requestsLimit: Int = 0,
    val requestsUsed: Int = 0,
    val requestsRemaining: Int = 0,
    val ttl: Int = 0,
    val resetAt: String = ""
)

@Serializable
data class MovieCollection(
    val category: String = "",
    val slug: String = "",
    val moviesCount: Int = 0,
    val coverUrl: String = "",
    val coverPreviewUrl: String = "",
    val name: String = "",
    val updatedAt: String = "",
    val createdAt: String = ""
)

@Serializable
data class MovieCollectionPage(
    val collections: List<MovieCollection> = emptyList(),
    val limit: Int = 0,
    val next: String? = null,
    val prev: String? = null,
    val hasNext: Boolean = false,
    val hasPrev: Boolean = false,
    val total: Int = 0
)
