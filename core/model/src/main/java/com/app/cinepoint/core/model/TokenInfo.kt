package com.app.cinepoint.core.model

data class TokenInfo(
    val requestsLimit: Int = 0,
    val requestsUsed: Int = 0,
    val requestsRemaining: Int = 0,
    val ttl: Int = 0,
    val resetAt: String = "",
)
