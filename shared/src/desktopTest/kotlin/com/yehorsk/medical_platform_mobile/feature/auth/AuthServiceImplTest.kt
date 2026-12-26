package com.yehorsk.medical_platform_mobile.feature.auth

import com.yehorsk.medical_platform_mobile.feature.auth.data.AuthServiceImpl
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.login.viewmodel.LoginForm
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.authJson
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.token
import com.yehorsk.medical_platform_mobile.testing.unused
import com.yehorsk.medical_platform_mobile.testing.userJson
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals

class AuthServiceImplTest {

    private val session = InMemorySession(authDto("userA", "tokenA", "refreshA"))
    private val tokensSentToMe = mutableListOf<String?>()

    private val service = AuthServiceImpl(
        httpClient = fakeClient(session) { request ->
            when (request.path) {
                "/auth/logout" -> FakeResponse(503)
                "/auth/login" -> FakeResponse(200, authJson("userB", "tokenB", "refreshB"))
                else -> {
                    tokensSentToMe += request.token
                    FakeResponse(200, """{"data":${userJson("user")},"message":""}""")
                }
            }
        },
        settingsStorage = unused()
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
}
