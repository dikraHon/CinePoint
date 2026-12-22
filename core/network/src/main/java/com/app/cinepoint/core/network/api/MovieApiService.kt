package com.app.cinepoint.core.network.api

import com.app.cinepoint.core.network.model.MovieCollectionResponseDto
import com.app.cinepoint.core.network.model.MovieDto
import com.app.cinepoint.core.network.model.MovieResponseDto
import com.app.cinepoint.core.network.model.TokenInfoDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface MovieApiService {

    @GET("v1.5/movie")
    suspend fun getMovies(
        @Query("limit") limit: Int = DEFAULT_PAGE_LIMIT,
        @Query("next") next: String? = null,
        @Query("prev") prev: String? = null,
        @Query("selectFields") selectFields: List<String>? = null,
        @Query("notNullFields") notNullFields: List<String>? = DEFAULT_MOVIE_NOT_NULL_FIELDS,
        @Query("similarMovies.id") similarMovieIds: List<String>? = null,
        @Query("sortField") sortField: List<String>? = null,
        @Query("sortType") sortType: List<String>? = null,
        @Query("withCount") withCount: Boolean = false,
    ): MovieResponseDto

    @GET("v1.5/movie/{id}")
    suspend fun getMovieById(
        @Path("id") id: Long,
    ): MovieDto

    @GET("v1.5/movie/search")
    suspend fun searchMovies(
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = DEFAULT_PAGE_LIMIT,
    ): MovieResponseDto

    @GET("v1.5/movie/random")
    suspend fun getRandomMovie(): MovieDto

    @GET("v1.5/token")
    suspend fun getTokenInfo(): TokenInfoDto

    @GET("v1.5/list")
    suspend fun getMovieCollections(
        @Query("category") category: String? = null,
        @Query("next") next: String? = null,
        @Query("limit") limit: Int = DEFAULT_PAGE_LIMIT,
        @Query("notNullFields") notNullFields: List<String>? = DEFAULT_COLLECTION_NOT_NULL_FIELDS,
    ): MovieCollectionResponseDto

    companion object {
        const val DEFAULT_PAGE_LIMIT = 10
        val DEFAULT_MOVIE_NOT_NULL_FIELDS = listOf("name", "poster.url")
        val DEFAULT_COLLECTION_NOT_NULL_FIELDS = listOf("name", "cover.url")
    }
}
