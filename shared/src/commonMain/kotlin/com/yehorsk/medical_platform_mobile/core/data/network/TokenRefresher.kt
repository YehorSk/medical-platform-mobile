package com.yehorsk.medical_platform_mobile.core.data.network

import com.yehorsk.medical_platform_mobile.core.data.network.dto.request.RefreshRequestDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseWithData
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.util.AuthEventManager
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.auth.data.dto.AuthDataDto
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.request.HttpRequestBuilder
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed interface RefreshResult {
    data class Refreshed(val tokens: BearerTokens) : RefreshResult
    data object LoggedOut : RefreshResult
    data object Failed : RefreshResult
}

class TokenRefresher(
    private val sessionStorage: SessionStorage,
    private val authEventManager: AuthEventManager,
    private val logger: MainLogger
) {
    private val mutex = Mutex()

    private var lastRefreshFailed = false

    suspend fun refresh(
        client: HttpClient,
        staleAccessToken: String?,
        markRequest: HttpRequestBuilder.() -> Unit = {}
    ): RefreshResult = mutex.withLock {
        withContext(NonCancellable) { refreshSession(client, staleAccessToken, markRequest) }
    }

    private suspend fun refreshSession(
        client: HttpClient,
        staleAccessToken: String?,
        markRequest: HttpRequestBuilder.() -> Unit
    ): RefreshResult {
        val authInfo = sessionStorage.observeAuthData().firstOrNull()
        if (authInfo == null || authInfo.refreshToken.isBlank()) {
            sessionStorage.clearAuthData()
            return RefreshResult.LoggedOut
        }

        if (staleAccessToken != null && authInfo.accessToken != staleAccessToken) {
            lastRefreshFailed = false
            return RefreshResult.Refreshed(
                BearerTokens(authInfo.accessToken, authInfo.refreshToken)
            )
        }

        val result = client.post<RefreshRequestDto, ApiResponseWithData<AuthDataDto>>(
            route = "/auth/refresh",
            body = RefreshRequestDto(refreshToken = authInfo.refreshToken),
            builder = { markRequest() }
        )

        if (sessionStorage.getRefreshToken() != authInfo.refreshToken) {
            return RefreshResult.LoggedOut
        }

        return when (result) {
            is Result.Success -> {
                lastRefreshFailed = false
                sessionStorage.setAuthData(result.data.data)
                RefreshResult.Refreshed(
                    BearerTokens(
                        accessToken = result.data.data.accessToken,
                        refreshToken = result.data.data.refreshToken
                    )
                )
            }
            is Result.Failure -> {
                logger.debug("TokenRefresher refresh failed -> ${result.error}")
                if (result.error.isSessionRejected()) {
                    sessionStorage.clearAuthData()
                    authEventManager.triggerLogout()
                    RefreshResult.LoggedOut
                } else {
                    lastRefreshFailed = true
                    RefreshResult.Failed
                }
            }
        }
    }

    suspend fun onUnauthorizedAfterRefresh(path: String) = mutex.withLock {
        if (lastRefreshFailed) return@withLock
        sessionStorage.observeAuthData().firstOrNull() ?: return@withLock
        logger.debug("TokenRefresher 401 on $path after refresh, ending session")
        sessionStorage.clearAuthData()
        authEventManager.triggerLogout()
    }

    private fun DataError.Remote.isSessionRejected(): Boolean = when (this) {
        DataError.Remote.Status.UNAUTHORIZED,
        DataError.Remote.Status.FORBIDDEN,
        DataError.Remote.Status.BAD_REQUEST,
        DataError.Remote.Status.NOT_FOUND -> true
        else -> false
    }
}
