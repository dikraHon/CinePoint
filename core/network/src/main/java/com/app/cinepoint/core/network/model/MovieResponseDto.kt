package com.app.cinepoint.core.network.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MovieResponseDto(
    @Json(name = "docs") val docs: List<MovieDto> = emptyList(),
    @Json(name = "limit") val limit: Int? = null,
    @Json(name = "next") val next: String? = null,
    @Json(name = "prev") val prev: String? = null,
    @Json(name = "hasNext") val hasNext: Boolean? = null,
    @Json(name = "hasPrev") val hasPrev: Boolean? = null,
    @Json(name = "total") val total: Int? = null,
    @Json(name = "page") val page: Int? = null,
    @Json(name = "pages") val pages: Int? = null,
)
