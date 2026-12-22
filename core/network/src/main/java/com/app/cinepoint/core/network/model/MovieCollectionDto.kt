package com.app.cinepoint.core.network.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MovieCollectionDto(
    @Json(name = "category") val category: String? = null,
    @Json(name = "slug") val slug: String? = null,
    @Json(name = "moviesCount") val moviesCount: Int? = null,
    @Json(name = "cover") val cover: ImageDto? = null,
    @Json(name = "name") val name: String? = null,
    @Json(name = "updatedAt") val updatedAt: String? = null,
    @Json(name = "createdAt") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class MovieCollectionResponseDto(
    @Json(name = "docs") val docs: List<MovieCollectionDto> = emptyList(),
    @Json(name = "limit") val limit: Int? = null,
    @Json(name = "next") val next: String? = null,
    @Json(name = "prev") val prev: String? = null,
    @Json(name = "hasNext") val hasNext: Boolean? = null,
    @Json(name = "hasPrev") val hasPrev: Boolean? = null,
    @Json(name = "total") val total: Int? = null,
)
