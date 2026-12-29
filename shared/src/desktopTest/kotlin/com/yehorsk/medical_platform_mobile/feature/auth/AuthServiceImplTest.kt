package com.yehorsk.medical_platform_mobile.feature.auth

import com.yehorsk.medical_platform_mobile.core.domain.model.UserLang
import com.yehorsk.medical_platform_mobile.core.domain.repository.DeviceIdStorage
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.auth.data.AuthServiceImpl
import com.yehorsk.medical_platform_mobile.feature.auth.data.mappers.toLoginRequestDto
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.login.viewmodel.LoginForm
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.authJson
import com.yehorsk.medical_platform_mobile.testing.bodyText
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.token
import com.yehorsk.medical_platform_mobile.testing.unused
import com.yehorsk.medical_platform_mobile.testing.userJson
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AuthServiceImplTest {

    private val session = InMemorySession(authDto("userA", "tokenA", "refreshA"))
    private val tokensSentToMe = mutableListOf<String?>()
    private var loginBody = ""
    private var loginResponse = FakeResponse(200, authJson("userB", "tokenB", "refreshB"))

    private val service = AuthServiceImpl(
        httpClient = fakeClient(session) { request ->
            when (request.path) {
                "/auth/logout" -> FakeResponse(503)
                "/auth/login" -> {
                    loginBody = request.bodyText
                    loginResponse
                }
                else -> {
                    tokensSentToMe += request.token
                    FakeResponse(200, """{"data":${userJson("user")},"message":""}""")
                }
            }
        },
        settingsStorage = unused(),
        deviceIdStorage = object : DeviceIdStorage {
            override suspend fun getDeviceId() = "3f0c9a52-7d0e-4b57-9a43-0d6f1c0b8e11"
        }
    )

    private suspend fun signInAsUserB() {
        service.login(LoginForm(email = "b", password = "b"))
        session.setAuthData(authDto("userB", "tokenB", "refreshB"))
        service.me()
    }

    @Test
    fun nextUserNeverSendsPreviousTokenAfterFailedLogout() = runBlocking {
        service.me()
        service.logout()
        session.clearAuthData()
        signInAsUserB()
        assertEquals(listOf<String?>("tokenA", "tokenB"), tokensSentToMe)
    }

    @Test
    fun nextUserNeverSendsPreviousTokenWhenSessionEndsWithoutLogout() = runBlocking {
        service.me()
        session.clearAuthData()
        signInAsUserB()
        assertEquals(listOf<String?>("tokenA", "tokenB"), tokensSentToMe)
    }

    @Test
    fun nextUserNeverSendsPreviousTokenWhenLoginReplacesTheSession() = runBlocking {
        service.me()
        session.setAuthData(authDto("userB", "tokenB", "refreshB"))
        service.me()
        assertEquals(listOf<String?>("tokenA", "tokenB"), tokensSentToMe)
    }

    @Test
    fun loginSendsTheDevice() = runBlocking {
        service.login(LoginForm(email = "b@test.com", password = "secret", lang = UserLang.entries.first()))
        assertEquals(
            mapOf(
                "email" to "b@test.com",
                "password" to "secret",
                "lang" to UserLang.entries.first().name,
                "deviceId" to "3f0c9a52-7d0e-4b57-9a43-0d6f1c0b8e11",
                "deviceName" to System.getProperty("os.name")
            ),
            Json.parseToJsonElement(loginBody).jsonObject.mapValues { it.value.jsonPrimitive.content }
        )
    }

    @Test
    fun longDeviceNameIsShortened() {
        val request = LoginForm(email = "b", password = "b").toLoginRequestDto("id", " " + "x".repeat(150))
        assertEquals("x".repeat(100), request.deviceName)
    }

    @Test
    fun loginTellsAnUnapprovedDoctorFromAnUnverifiedEmail() = runBlocking {
        mapOf(
            "DOCTOR_NOT_APPROVED" to DataError.Remote.Status.DOCTOR_NOT_APPROVED,
            "EMAIL_NOT_VERIFIED" to DataError.Remote.Status.FORBIDDEN
        ).forEach { (code, expected) ->
            loginResponse = FakeResponse(403, """{"errorCode":"$code","message":""}""")
            val result = service.login(LoginForm(email = "b", password = "b"))
            assertEquals(expected, assertIs<Result.Failure<DataError.Remote>>(result).error)
        }
    }
}
