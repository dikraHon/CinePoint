package com.app.cinepoint.core.model

data class MovieCollection(
    val category: String = "",
    val slug: String = "",
    val moviesCount: Int = 0,
    val coverUrl: String = "",
    val coverPreviewUrl: String = "",
    val name: String = "",
    val updatedAt: String = "",
    val createdAt: String = "",
)

data class MovieCollectionPage(
    val collections: List<MovieCollection> = emptyList(),
    val limit: Int = 0,
    val nextCursor: String? = null,
    val prevCursor: String? = null,
    val hasNext: Boolean = false,
    val hasPrev: Boolean = false,
    val total: Int? = null,
)
