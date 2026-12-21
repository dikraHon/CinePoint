package com.app.cinepoint.core.model

import kotlinx.serialization.Serializable

@Serializable
data class MovieDetails(
    val id: Long,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String?,
    val voteAverage: Double,
    val voteCount: Int,
    val runtime: Int?,
    val tagline: String?,
    val genres: List<String>
)
