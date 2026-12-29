package com.yehorsk.medical_platform_mobile.core.data.network

import com.yehorsk.medical_platform_mobile.feature.auth.data.AuthServiceImpl
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.authJson
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.token
import com.yehorsk.medical_platform_mobile.testing.unused
import com.yehorsk.medical_platform_mobile.testing.userJson
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TokenRefresherTest {

    private val session = InMemorySession(authDto("user", "expired", "refresh1"))
    private val refreshStarted = CompletableDeferred<Unit>()
    private val serverMayAnswer = CountDownLatch(1)

    private val service = AuthServiceImpl(
        httpClient = fakeClient(session) { request ->
            when {
                request.path == "/auth/refresh" -> {
                    refreshStarted.complete(Unit)
                    serverMayAnswer.await(5, TimeUnit.SECONDS)
                    FakeResponse(200, authJson("user", "access2", "refresh2"))
                }
                request.token == "access2" -> FakeResponse(200, """{"data":${userJson("user")},"message":""}""")
                else -> FakeResponse(401)
            }
        },
        settingsStorage = unused(),
        deviceIdStorage = unused()
    )

    @Test
    fun refreshedTokensAreSavedWhenTheCallerIsCancelled() = runBlocking {
        val request = launch(Dispatchers.Default) { service.me() }
        refreshStarted.await()
        request.cancel()
        serverMayAnswer.countDown()
        request.join()
        assertEquals("refresh2", session.getRefreshToken())
    }

    @Test
    fun refreshFinishingAfterLogoutDoesNotRestoreTheSession() = runBlocking {
        val request = launch(Dispatchers.Default) { service.me() }
        refreshStarted.await()
        session.clearAuthData()
        serverMayAnswer.countDown()
        request.join()
        assertNull(session.getRefreshToken())
    }
}
