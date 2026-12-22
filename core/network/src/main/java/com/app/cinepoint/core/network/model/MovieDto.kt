package com.app.cinepoint.core.network.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MovieDto(
    @Json(name = "id") val id: Long,
    @Json(name = "name") val name: String? = null,
    @Json(name = "alternativeName") val alternativeName: String? = null,
    @Json(name = "enName") val enName: String? = null,
    @Json(name = "year") val year: Int? = null,
    @Json(name = "description") val description: String? = null,
    @Json(name = "shortDescription") val shortDescription: String? = null,
    @Json(name = "movieLength") val movieLength: Int? = null,
    @Json(name = "rating") val rating: RatingDto? = null,
    @Json(name = "poster") val poster: ImageDto? = null,
    @Json(name = "backdrop") val backdrop: ImageDto? = null,
    @Json(name = "genres") val genres: List<NamedItemDto>? = null,
    @Json(name = "countries") val countries: List<NamedItemDto>? = null,
    @Json(name = "type") val type: String? = null,
)

@JsonClass(generateAdapter = true)
data class RatingDto(
    @Json(name = "kp") val kp: Double? = null,
    @Json(name = "imdb") val imdb: Double? = null,
    @Json(name = "tmdb") val tmdb: Double? = null,
    @Json(name = "filmCritics") val filmCritics: Double? = null,
    @Json(name = "russianFilmCritics") val russianFilmCritics: Double? = null,
    @Json(name = "await") val await: Double? = null,
)

@JsonClass(generateAdapter = true)
data class ImageDto(
    @Json(name = "url") val url: String? = null,
    @Json(name = "previewUrl") val previewUrl: String? = null,
)

@JsonClass(generateAdapter = true)
data class NamedItemDto(
    @Json(name = "name") val name: String? = null,
)
