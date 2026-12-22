package com.app.cinepoint.core.model

data class MoviePage(
    val movies: List<Movie> = emptyList(),
    val limit: Int = 0,
    val nextCursor: String? = null,
    val prevCursor: String? = null,
    val hasNext: Boolean = false,
    val hasPrev: Boolean = false,
    val total: Int? = null,
)
