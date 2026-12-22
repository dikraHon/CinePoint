package com.app.cinepoint.core.network.model

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TokenInfoDto(
    @Json(name = "requestsLimit") val requestsLimit: Int? = null,
    @Json(name = "requestsUsed") val requestsUsed: Int? = null,
    @Json(name = "requestsRemaining") val requestsRemaining: Int? = null,
    @Json(name = "ttl") val ttl: Int? = null,
    @Json(name = "resetAt") val resetAt: String? = null,
)
