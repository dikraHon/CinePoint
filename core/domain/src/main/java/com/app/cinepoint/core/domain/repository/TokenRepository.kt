package com.app.cinepoint.core.domain.repository

import com.app.cinepoint.core.model.TokenInfo

interface TokenRepository {
    suspend fun getTokenInfo(): Result<TokenInfo>
}
