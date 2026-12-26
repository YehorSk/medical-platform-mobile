package com.yehorsk.medical_platform_mobile.core.data.network

import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class ChatSocketTest {

    @Test
    fun handshakeRejectedWith401IsReportedAsExpiredToken() = runBlocking {
        val client = fakeClient(InMemorySession(authDto("user", "expired", "refresh"))) { FakeResponse(401) }
        val error = assertFailsWith<SocketAuthException.TokenExpired> { client.openChatSocket("expired") }
        assertEquals("expired", error.accessToken)
    }
}
