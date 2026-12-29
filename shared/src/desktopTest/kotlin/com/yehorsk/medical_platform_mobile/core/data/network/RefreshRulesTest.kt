package com.yehorsk.medical_platform_mobile.core.data.network

import com.yehorsk.medical_platform_mobile.core.util.AuthEvent
import com.yehorsk.medical_platform_mobile.core.util.AuthEventManager
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.auth.data.AuthServiceImpl
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.authJson
import com.yehorsk.medical_platform_mobile.testing.dataOrFail
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.sessionManager
import com.yehorsk.medical_platform_mobile.testing.token
import com.yehorsk.medical_platform_mobile.testing.unused
import com.yehorsk.medical_platform_mobile.testing.userJson
import com.yehorsk.medical_platform_mobile.util.UiText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.error_doctor_not_approved
import medicalplatformmobile.shared.generated.resources.error_unauthorized
import okhttp3.Request
import org.jetbrains.compose.resources.StringResource
import java.io.IOException
import java.util.concurrent.atomic.AtomicInteger
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class RefreshRulesTest {

    private val refreshes = AtomicInteger()
    private val session = InMemorySession(authDto("user", "expired", "refresh1"))
    private val events = AuthEventManager()

    private fun service(
        isAccepted: (Request) -> Boolean = { it.token == "access2" },
        refresh: () -> FakeResponse
    ) = AuthServiceImpl(
        fakeClient(session, sessionManager(session, events = events)) { request ->
            when {
                request.path == "/auth/refresh" -> {
                    refreshes.incrementAndGet()
                    Thread.sleep(100)
                    refresh()
                }
                isAccepted(request) -> FakeResponse(200, """{"data":${userJson("user")},"message":""}""")
                else -> FakeResponse(401)
            }
        },
        unused(),
        unused()
    )

    private fun assertSignedOut(service: AuthServiceImpl, message: StringResource) = runBlocking {
        service.me()
        assertNull(session.getRefreshToken())
        val event = assertIs<AuthEvent.SignedOut>(withTimeout(5_000) { events.authEvents.first() })
        assertEquals(message, assertIs<UiText.Resource>(event.message).id)
    }

    private fun assertStaysSignedIn(error: DataError.Remote, refresh: () -> FakeResponse) = runBlocking {
        val result = assertIs<Result.Failure<DataError.Remote>>(service(refresh = refresh).me())
        assertEquals(error, result.error)
        assertEquals("refresh1", session.getRefreshToken())
    }

    @Test
    fun refresh401SignsOut() =
        assertSignedOut(service { FakeResponse(401) }, UiRes.string.error_unauthorized)

    @Test
    fun refresh403SignsOut() =
        assertSignedOut(service { FakeResponse(403) }, UiRes.string.error_unauthorized)

    @Test
    fun unapprovedDoctorIsSignedOutWithTheReason() = assertSignedOut(
        service { FakeResponse(403, """{"errorCode":"DOCTOR_NOT_APPROVED","message":""}""") },
        UiRes.string.error_doctor_not_approved
    )

    @Test
    fun refresh400StaysSignedIn() = assertStaysSignedIn(DataError.Remote.Status.BAD_REQUEST) { FakeResponse(400) }

    @Test
    fun refresh404StaysSignedIn() = assertStaysSignedIn(DataError.Remote.Status.NOT_FOUND) { FakeResponse(404) }

    @Test
    fun refresh429StaysSignedIn() =
        assertStaysSignedIn(DataError.Remote.Status.TOO_MANY_REQUESTS) { FakeResponse(429) }

    @Test
    fun refresh503StaysSignedIn() = assertStaysSignedIn(DataError.Remote.Status.SERVER_ERROR) { FakeResponse(503) }

    @Test
    fun refreshWithoutConnectionStaysSignedIn() =
        assertStaysSignedIn(DataError.Remote.Status.NO_INTERNET) { throw IOException("offline") }

    @Test
    fun simultaneousRequestsShareOneRefresh() = runBlocking {
        val service = service { FakeResponse(200, authJson("user", "access2", "refresh2")) }
        List(8) { async(Dispatchers.Default) { service.me() } }.awaitAll().forEach { it.dataOrFail() }
        assertEquals(1, refreshes.get())
        assertEquals("refresh2", session.getRefreshToken())
    }

    @Test
    fun simultaneousRequestsShareOneFailedRefresh() = runBlocking {
        val service = service { FakeResponse(503) }
        val results = List(8) { async(Dispatchers.Default) { service.me() } }.awaitAll()
        assertEquals(1, refreshes.get())
        assertEquals(
            setOf<DataError.Remote>(DataError.Remote.Status.SERVER_ERROR),
            results.map { assertIs<Result.Failure<DataError.Remote>>(it).error }.toSet()
        )
    }

    @Test
    fun requestRejectedAgainAfterASuccessfulRefreshDoesNotSignOut() = runBlocking {
        val service = service(isAccepted = { false }) { FakeResponse(200, authJson("user", "access2", "refresh2")) }
        assertIs<Result.Failure<DataError.Remote>>(service.me())
        assertEquals(1, refreshes.get())
        assertEquals("refresh2", session.getRefreshToken())
    }
}
