package com.yehorsk.medical_platform_mobile.core.data.network

import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import io.ktor.websocket.CloseReason
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.time.Duration

class ChatSocketTest {

    @Test
    fun handshakeRejectedWith401IsReportedAsExpiredToken() = runBlocking {
        val client = fakeClient(InMemorySession(authDto("user", "expired", "refresh"))) { FakeResponse(401) }
        val error = assertFailsWith<SocketAuthException.Rejected> { client.openChatSocket("expired") }
        assertEquals("expired", error.accessToken)
    }

    @Test
    fun sessionAndTokenCloseReasonsLeadToARefresh() {
        listOf("Session ended", "Token expired", "Authentication failed").forEach { reason ->
            assertIs<SocketAuthException.Rejected>(closedWith(reason))
        }
    }

    @Test
    fun missingTermsAreRecognized() {
        assertIs<SocketAuthException.TermsRequired>(closedWith("Terms not accepted"))
    }

    @Test
    fun otherClosuresReconnectAsUsual() {
        assertNull(closedWith("Something else"))
        assertNull(closedWith("Session ended", CloseReason.Codes.NORMAL))
    }

    private fun closedWith(
        reason: String,
        code: CloseReason.Codes = CloseReason.Codes.VIOLATED_POLICY
    ): SocketAuthException? = SocketAuthException.from(CloseReason(code, reason), "access", Duration.ZERO)
}
