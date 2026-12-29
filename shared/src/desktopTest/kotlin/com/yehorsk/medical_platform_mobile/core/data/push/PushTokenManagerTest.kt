package com.yehorsk.medical_platform_mobile.core.data.push

import com.yehorsk.medical_platform_mobile.core.domain.service.DeviceTokenService
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.EmptyResult
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.auth.data.dto.AuthDataDto
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.jwt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PushTokenManagerTest {

    private val calls = Channel<String>(Channel.UNLIMITED)
    private val scope = CoroutineScope(Job() + Dispatchers.Default)
    private val session = InMemorySession()

    private val provider = object : PushTokenProvider() {
        override suspend fun getToken(): String = "fcm"
        override suspend fun deleteToken() {
            calls.send("delete")
        }
    }

    private val service = object : DeviceTokenService {
        override suspend fun register(token: String): EmptyResult<DataError.Remote> {
            calls.send("register $token")
            return Result.Success(Unit)
        }
    }

    init {
        PushTokenManager(session, service, provider, scope)
    }

    @AfterTest
    fun tearDown() = scope.cancel()

    private fun signedIn(sessionId: String, version: Int = 1, termsAccepted: Boolean = true): AuthDataDto =
        authDto("user", jwt(sessionId, version), "refresh").let {
            it.copy(user = it.user.copy(termsAccepted = termsAccepted))
        }

    private suspend fun nextCall() = withTimeout(5_000) { calls.receive() }
    private suspend fun assertNoCalls() = assertNull(withTimeoutOrNull(300) { calls.receive() })

    @Test
    fun everyLoginRegistersEvenForTheSameUserAndToken() = runBlocking {
        session.setAuthData(signedIn("session1"))
        assertEquals("register fcm", nextCall())

        session.setAuthData(signedIn("session1", version = 2))
        assertNoCalls()

        session.setAuthData(signedIn("session2"))
        assertEquals("register fcm", nextCall())
        assertNoCalls()
    }

    @Test
    fun registrationWaitsUntilTheTermsAreAccepted() = runBlocking {
        session.setAuthData(signedIn("session1", termsAccepted = false))
        assertNoCalls()

        session.updateAuthData { it.copy(user = it.user.copy(termsAccepted = true)) }
        assertEquals("register fcm", nextCall())
        assertNoCalls()
    }

    @Test
    fun signOutDeletesTheTokenOnce() = runBlocking {
        session.setAuthData(signedIn("session1"))
        assertEquals("register fcm", nextCall())

        session.clearAuthData()
        assertEquals("delete", nextCall())
        assertNoCalls()
    }
}
