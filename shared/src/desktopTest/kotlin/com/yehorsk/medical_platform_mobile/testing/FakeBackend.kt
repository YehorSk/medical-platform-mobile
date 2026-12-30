package com.yehorsk.medical_platform_mobile.testing

import com.yehorsk.medical_platform_mobile.core.data.network.HttpClientFactory
import com.yehorsk.medical_platform_mobile.core.data.network.TokenRefresher
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.UserResponseDto
import com.yehorsk.medical_platform_mobile.core.data.session.SessionManager
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SettingsStorage
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.auth.data.dto.AuthDataDto
import com.yehorsk.medical_platform_mobile.feature.auth.data.mappers.toAuthData
import com.yehorsk.medical_platform_mobile.feature.auth.data.mappers.toAuthDataDto
import com.yehorsk.medical_platform_mobile.feature.auth.domain.models.AuthData
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.lang.reflect.Proxy
import kotlin.io.encoding.Base64

data class FakeResponse(val status: Int, val body: String = "{}")

val Request.path: String get() = url.encodedPath.removePrefix("/api")
val Request.token: String? get() = header("Authorization")?.removePrefix("Bearer ")
val Request.bodyText: String get() = Buffer().also { body?.writeTo(it) }.readUtf8()

fun fakeClient(
    session: SessionStorage,
    sessionManager: SessionManager = sessionManager(session),
    language: Flow<AppLanguage> = flowOf(AppLanguage.ENGLISH),
    respond: (Request) -> FakeResponse
): HttpClient {
    val engine = OkHttp.create {
        addInterceptor { chain ->
            val fake = respond(chain.request())
            Response.Builder()
                .request(chain.request())
                .protocol(Protocol.HTTP_1_1)
                .code(fake.status)
                .message("fake")
                .header("Content-Type", "application/json")
                .body(fake.body.toResponseBody("application/json".toMediaType()))
                .build()
        }
    }
    val settings = object : SettingsStorage by unused() {
        override fun observeLanguage() = language
    }
    return HttpClientFactory(session, settings, TokenRefresher(session, sessionManager, SilentLogger), SilentLogger)
        .create(engine)
}

class InMemorySession(initial: AuthDataDto? = null) : SessionStorage {
    private val data = MutableStateFlow(initial?.toAuthData())
    override fun observeAuthData(): Flow<AuthData?> = data
    override suspend fun setAuthData(authData: AuthDataDto) {
        data.value = authData.toAuthData()
    }
    override suspend fun updateAuthData(transform: (AuthDataDto) -> AuthDataDto) =
        data.update { current -> current?.let { transform(it.toAuthDataDto()).toAuthData() } }
    override suspend fun clearAuthData() {
        data.value = null
    }
    override suspend fun getAccessToken(): String? = data.value?.accessToken
    override suspend fun getRefreshToken(): String? = data.value?.refreshToken
}

object SilentLogger : MainLogger {
    override fun debug(message: String) = Unit
    override fun info(message: String) = Unit
    override fun warn(message: String) = Unit
    override fun error(message: String, throwable: Throwable?) = Unit
}

fun <T> Result<T, *>.dataOrFail(): T = when (this) {
    is Result.Success -> data
    is Result.Failure -> error("Request failed: $error")
}

inline fun <reified T> unused(): T = Proxy.newProxyInstance(
    T::class.java.classLoader,
    arrayOf(T::class.java)
) { _, method, _ -> error("Unexpected call to ${method.name}") } as T

fun jwt(sessionId: String, version: Int = 1) =
    "h.${Base64.UrlSafe.encode("""{"sid":"$sessionId","v":$version}""".encodeToByteArray())}.s"

fun userJson(id: String) =
    """{"id":"$id","email":"$id@test.com","firstName":"$id","lastName":"Test","role":"PATIENT","title":"","phone":"","address":"","emergencyContactPhone":"","emergencyContactName":""}"""

fun authJson(id: String, access: String, refresh: String) =
    """{"data":{"user":${userJson(id)},"accessToken":"$access","refreshToken":"$refresh"},"message":""}"""

fun authDto(id: String, access: String, refresh: String) =
    AuthDataDto(Json.decodeFromString<UserResponseDto>(userJson(id)), access, refresh)
