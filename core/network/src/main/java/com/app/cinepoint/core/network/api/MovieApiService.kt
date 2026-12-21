package com.app.cinepoint.core.network.api

import com.app.cinepoint.core.model.Movie
import com.app.cinepoint.core.model.MovieCollection
import com.app.cinepoint.core.model.TokenInfo
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class MovieResponse(
    val docs: List<Movie> = emptyList(),
    val total: Int = 0,
    val limit: Int = 0,
    val page: Int = 0,
    val pages: Int = 0
)

@JsonClass(generateAdapter = true)
data class MovieCollectionResponse(
    val docs: List<MovieCollection> = emptyList(),
    val total: Int = 0,
    val limit: Int = 0,
    val page: Int = 0,
    val pages: Int = 0
)

interface MovieApiService {

    @GET("v1.5/movie")
    suspend fun getMovies(
        @Query("limit") limit: Int = 10,
        @Query("page") page: Int = 1,
        @Query("notNullFields") notNullFields: List<String> = listOf("name", "poster.url")
    ): MovieResponse

    @GET("v1.5/movie/{id}")
    suspend fun getMovieById(
        @Path("id") id: Long
    ): Movie

    @GET("v1.5/movie/search")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10
    ): MovieResponse

    @GET("v1.5/movie/random")
    suspend fun getRandomMovie(): Movie

    @GET("v1.5/token")
    suspend fun getTokenInfo(): TokenInfo

    @GET("v1.5/list")
    suspend fun getMovieCollections(
        @Query("category") category: String? = null,
        @Query("next") next: String? = null,
        @Query("limit") limit: Int = 10,
        @Query("notNullFields") notNullFields: List<String> = listOf("name", "cover.url")
    ): MovieCollectionResponse
}
