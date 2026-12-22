package com.app.cinepoint.core.data.repository

import com.app.cinepoint.core.data.mapper.toDomain
import com.app.cinepoint.core.data.util.runSuspendCatching
import com.app.cinepoint.core.domain.repository.TokenRepository
import com.app.cinepoint.core.model.TokenInfo
import com.app.cinepoint.core.network.api.MovieApiService
import javax.inject.Inject

class TokenRepositoryImpl @Inject constructor(
    private val apiService: MovieApiService,
) : TokenRepository {

    override suspend fun getTokenInfo(): Result<TokenInfo> = runSuspendCatching {
        apiService.getTokenInfo().toDomain()
    }
}
