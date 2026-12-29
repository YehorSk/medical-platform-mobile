package com.yehorsk.medical_platform_mobile.core.data.network

import com.yehorsk.medical_platform_mobile.core.data.network.dto.request.RefreshRequestDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseWithData
import com.yehorsk.medical_platform_mobile.core.data.session.SessionManager
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import com.yehorsk.medical_platform_mobile.feature.auth.data.dto.AuthDataDto
import io.ktor.client.HttpClient
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.request.HttpRequestBuilder
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.seconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource

sealed interface RefreshResult {
    data class Refreshed(val tokens: BearerTokens) : RefreshResult
    data object LoggedOut : RefreshResult
    data class Failed(val error: DataError.Remote) : RefreshResult
}

class TokenRefresher(
    private val sessionStorage: SessionStorage,
    private val sessionManager: SessionManager,
    private val logger: MainLogger
) {
    private val mutex = Mutex()

    private var lastFailure: Pair<DataError.Remote, TimeMark>? = null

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
        val authInfo = sessionStorage.observeAuthData().firstOrNull() ?: return RefreshResult.LoggedOut
        if (authInfo.refreshToken.isBlank()) {
            sessionManager.signOut()
            return RefreshResult.LoggedOut
        }

        if (authInfo.accessToken != staleAccessToken) {
            return RefreshResult.Refreshed(
                BearerTokens(authInfo.accessToken, authInfo.refreshToken)
            )
        }

        lastFailure?.let { (error, failedAt) ->
            if (failedAt.elapsedNow() < FAILURE_SHARED_FOR) return RefreshResult.Failed(error)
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
                sessionStorage.updateAuthData { current ->
                    if (current.refreshToken == authInfo.refreshToken) result.data.data else current
                }
                RefreshResult.Refreshed(
                    BearerTokens(
                        accessToken = result.data.data.accessToken,
                        refreshToken = result.data.data.refreshToken
                    )
                )
            }
            is Result.Failure -> {
                logger.debug("TokenRefresher refresh failed -> ${result.error}")
                when (result.error) {
                    DataError.Remote.Status.UNAUTHORIZED,
                    DataError.Remote.Status.FORBIDDEN -> {
                        sessionManager.signOut(DataError.Remote.Status.UNAUTHORIZED.toUiText())
                        RefreshResult.LoggedOut
                    }
                    DataError.Remote.Status.DOCTOR_NOT_APPROVED -> {
                        sessionManager.signOut(result.error.toUiText())
                        RefreshResult.LoggedOut
                    }
                    else -> {
                        lastFailure = result.error to TimeSource.Monotonic.markNow()
                        RefreshResult.Failed(result.error)
                    }
                }
            }
        }
    }

    private companion object {
        val FAILURE_SHARED_FOR = 1.seconds
    }
}
