package com.app.cinepoint.core.model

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
    val type: String = "",
) {
    val displayName: String
        get() = name.ifBlank { alternativeName.ifBlank { enName } }

    val displayPosterUrl: String
        get() = posterPreviewUrl.ifBlank { posterUrl }

    val displayDetailImageUrl: String
        get() = backdropUrl.ifBlank { posterUrl.ifBlank { posterPreviewUrl } }

    val displayDescription: String
        get() = description.ifBlank { shortDescription }
}

data class Rating(
    val kp: Double = 0.0,
    val imdb: Double = 0.0,
    val tmdb: Double = 0.0,
    val filmCritics: Double = 0.0,
    val russianFilmCritics: Double = 0.0,
    val await: Double = 0.0,
)

data class Genre(
    val name: String,
)

data class Country(
    val name: String,
)
