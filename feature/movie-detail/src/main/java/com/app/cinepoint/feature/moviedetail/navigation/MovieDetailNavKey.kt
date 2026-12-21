package com.app.cinepoint.feature.moviedetail.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data class MovieDetailNavKey(val movieId: Long) : NavKey
