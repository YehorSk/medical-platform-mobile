package com.yehorsk.medical_platform_mobile.feature.settings

import com.yehorsk.medical_platform_mobile.feature.settings.data.DeviceSessionServiceImpl
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.viewmodel.DevicesAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.viewmodel.DevicesState
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.viewmodel.DevicesViewModel
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

class DevicesViewModelTest {

    private val session = InMemorySession(authDto("user", "access", "refresh"))
    private val requests = CopyOnWriteArrayList<String>()
    private var deleteResponse = FakeResponse(200, """{"message":"done"}""")

    private val client = fakeClient(session) { request ->
        requests += "${request.method} ${request.path}"
        if (request.method == "DELETE") deleteResponse
        else FakeResponse(200, """{"data":[${sessionJson("other", null, false)},${sessionJson("this", "Pixel 8", true)}],"message":""}""")
    }

    private fun sessionJson(id: String, name: String?, current: Boolean): String {
        val deviceName = name?.let { "\"$it\"" }
        return """{"id":"$id","deviceName":$deviceName,"signedInAt":"2026-12-20T09:12:00Z","lastActiveAt":"2026-12-29T08:40:00Z","current":$current}"""
    }

    private fun withViewModel(block: suspend DevicesViewModel.() -> Unit) = runBlocking {
        withContext(Dispatchers.Main) {
            DevicesViewModel(DeviceSessionServiceImpl(client)).block()
        }
    }

    private suspend fun DevicesViewModel.loaded(): DevicesState =
        withTimeout(5_000) { uiState.first { it.sessions.isNotEmpty() && !it.isLoading } }

    private suspend fun awaitReload() = withTimeout(5_000) {
        while (requests.count { it == "GET /auth/sessions" } < 2) delay(20)
    }

    private suspend fun DevicesViewModel.end(id: String) {
        onAction(DevicesAction.OnEndSessionClicked(loaded().sessions.first { it.id == id }))
        onAction(DevicesAction.OnConfirmClicked)
    }

    @Test
    fun currentSessionComesFirst() = withViewModel {
        val sessions = loaded().sessions
        assertEquals(listOf("this", "other"), sessions.map { it.id })
        assertEquals(listOf("Pixel 8", null), sessions.map { it.deviceName })
        assertEquals(Instant.parse("2026-12-20T09:12:00Z"), sessions.first().signedInAt)
        assertTrue(sessions.first().isCurrent)
    }

    @Test
    fun endingAnotherSessionReloadsTheList() = withViewModel {
        end("other")
        awaitReload()
        assertTrue("DELETE /auth/sessions/other" in requests)
        assertEquals("refresh", session.getRefreshToken())
    }

    @Test
    fun alreadyEndedSessionReloadsTheList() = withViewModel {
        deleteResponse = FakeResponse(404, """{"errorCode":"SESSION_NOT_FOUND","message":""}""")
        end("other")
        awaitReload()
        assertNull(loaded().error)
        assertEquals("refresh", session.getRefreshToken())
    }

    @Test
    fun endingTheOtherSessionsReloadsTheList() = withViewModel {
        loaded()
        onAction(DevicesAction.OnEndOthersClicked)
        onAction(DevicesAction.OnConfirmClicked)
        awaitReload()
        assertTrue("DELETE /auth/sessions" in requests)
        assertEquals("refresh", session.getRefreshToken())
    }

    @Test
    fun listedNewSessionIsMarkedWithoutAReload() = withViewModel {
        loaded()
        onAction(DevicesAction.OnNewSessionOpened("other"))
        assertEquals("other", uiState.value.newSessionId)
        assertFalse(uiState.value.isLoading)
    }

    @Test
    fun missingNewSessionReloadsAndShowsTheList() = withViewModel {
        loaded()
        onAction(DevicesAction.OnNewSessionOpened("ended"))
        awaitReload()
        assertNull(loaded().error)
        assertEquals(2, loaded().sessions.size)
    }
}
