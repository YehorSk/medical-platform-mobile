package com.yehorsk.medical_platform_mobile.core.data.network

import com.yehorsk.medical_platform_mobile.core.util.DataErrorException
import co.touchlab.kermit.Logger
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SettingsStorage
import com.yehorsk.medical_platform_mobile.core.ui.locale.toLocale
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.api.Send
import io.ktor.client.plugins.api.SendingRequest
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.http.HttpHeaders
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.plugins.websocket.WebSockets
import io.ktor.client.statement.request
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.encodedPath
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.serialization.json.Json

class HttpClientFactory(
    private val sessionStorage: SessionStorage,
    private val settingsStorage: SettingsStorage,
    private val tokenRefresher: TokenRefresher,
    private val logger: MainLogger
) {

    fun create(engine: HttpClientEngine): HttpClient {
        return HttpClient(engine){
            install(ContentNegotiation) {
                json(
                    json = Json {
                        ignoreUnknownKeys = true
                        encodeDefaults = true
                    }
                )
            }
            install(HttpTimeout) {
                socketTimeoutMillis = 20_000L
                requestTimeoutMillis = 20_000L
            }
            install(Logging) {
                logger = object : io.ktor.client.plugins.logging.Logger {
                    override fun log(message: String) {
                        Logger.d(message)
                    }
                }
                level = LogLevel.ALL
                filter { request -> request.body !is MultiPartFormDataContent }
            }
            install(WebSockets) {
                pingIntervalMillis = 20_000L
            }
            defaultRequest {
                contentType(ContentType.Application.Json)
            }
            install(createLanguageHeader())
            install(createMultipartContentTypeFix())
            install(createSocketHandshakeGuard())
            install(Auth){
                bearer {
                    cacheTokens = false
                    loadTokens {
                        sessionStorage
                            .observeAuthData()
                            .firstOrNull()
                            ?.let {
                                BearerTokens(
                                    accessToken = it.accessToken,
                                    refreshToken = it.refreshToken
                                )
                            }
                    }
                    sendWithoutRequest { request ->
                        !isPublicRoute(request.url.encodedPath)
                    }
                    refreshTokens {
                        if(isPublicRoute(response.request.url.encodedPath)) {
                            return@refreshTokens null
                        }
                        logger.debug("HttpClientFactory refresh after ${response.status} on ${response.request.url.encodedPath}")
                        val rejectedToken = response.request.headers[HttpHeaders.Authorization]?.removePrefix("Bearer ")
                        val result = tokenRefresher.refresh(client, rejectedToken) {
                            markAsRefreshTokenRequest()
                        }
                        when (result) {
                            is RefreshResult.Refreshed -> result.tokens
                            RefreshResult.LoggedOut -> null
                            is RefreshResult.Failed -> throw DataErrorException(result.error)
                        }
                    }
                }
            }
        }
    }

    private fun createLanguageHeader() = createClientPlugin("LanguageHeader") {
        onRequest { request, _ ->
            request.headers[HttpHeaders.AcceptLanguage] =
                settingsStorage.observeLanguage().first().toLocale().language
        }
    }

    private fun createMultipartContentTypeFix() = createClientPlugin("MultipartContentTypeFix") {
        on(SendingRequest) { request, content ->
            if (content is MultiPartFormDataContent) {
                request.headers.remove(HttpHeaders.ContentType)
            }
        }
    }

    private fun createSocketHandshakeGuard() = createClientPlugin("SocketHandshakeGuard") {
        on(Send) { request ->
            val call = proceed(request)
            if (call.response.status == HttpStatusCode.Unauthorized && isSocketRoute(call.request.url.encodedPath)) {
                throw SocketHandshakeUnauthorizedException()
            }
            call
        }
    }

    private fun isSocketRoute(path: String): Boolean = path.contains("/ws/")

    private fun isPublicRoute(path: String): Boolean =
        isSocketRoute(path) || PUBLIC_AUTH_ROUTES.any { path.endsWith(it) }

    private companion object {
        val PUBLIC_AUTH_ROUTES = listOf(
            "/auth/login",
            "/auth/register",
            "/auth/refresh",
            "/auth/forgot-password",
            "/auth/verify-reset-code",
            "/auth/reset-password",
            "/auth/verify",
            "/auth/resend"
        )
    }

}