package com.yehorsk.medical_platform_mobile.feature.settings

import com.yehorsk.medical_platform_mobile.core.util.AuthEvent
import com.yehorsk.medical_platform_mobile.core.util.AuthEventManager
import com.yehorsk.medical_platform_mobile.feature.auth.data.AuthServiceImpl
import com.yehorsk.medical_platform_mobile.feature.settings.data.SettingsServiceImpl
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.update_password.viewmodel.UpdatePasswordAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.update_password.viewmodel.UpdatePasswordViewModel
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsViewModel
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.authJson
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.sessionManager
import com.yehorsk.medical_platform_mobile.testing.token
import com.yehorsk.medical_platform_mobile.testing.unused
import com.yehorsk.medical_platform_mobile.testing.userJson
import com.yehorsk.medical_platform_mobile.util.UiText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.password_changed_relogin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull

class SettingsViewModelTest {

    @Test
    fun savingProfileKeepsTokensRefreshedDuringTheRequest() = runBlocking {
        val session = InMemorySession(authDto("before", "expired", "refresh1"))
        val client = fakeClient(session) { request ->
            when {
                request.path == "/auth/refresh" -> FakeResponse(200, authJson("before", "access2", "refresh2"))
                request.token == "access2" -> FakeResponse(200, """{"data":${userJson("after")},"message":""}""")
                else -> FakeResponse(401)
            }
        }
        withContext(Dispatchers.Main) {
            val viewModel = SettingsViewModel(
                sessionStorage = session,
                sessionManager = sessionManager(session),
                authService = unused(),
                settingsService = SettingsServiceImpl(client),
                doctorService = unused(),
                scheduleService = unused(),
                specializationService = unused()
            )
            viewModel.onAction(SettingsAction.OnSaveDataClicked)
            val saved = withTimeout(5_000) {
                session.observeAuthData().filterNotNull().first { it.user.id == "after" }
            }
            assertEquals("access2" to "refresh2", saved.accessToken to saved.refreshToken)
        }
    }

    @Test
    fun logoutSignsOutEvenWhenTheServerFails() = runBlocking {
        val session = InMemorySession(authDto("user", "access", "refresh"))
        val events = AuthEventManager()
        withContext(Dispatchers.Main) {
            SettingsViewModel(
                sessionStorage = session,
                sessionManager = sessionManager(session, events = events),
                authService = AuthServiceImpl(fakeClient(session) { FakeResponse(503) }, unused(), unused()),
                settingsService = unused(),
                doctorService = unused(),
                scheduleService = unused(),
                specializationService = unused()
            ).onAction(SettingsAction.OnLogoutClicked)
            assertEquals(AuthEvent.SignedOut(null), withTimeout(5_000) { events.authEvents.first() })
        }
        assertNull(session.getRefreshToken())
    }

    @Test
    fun changedPasswordSignsOutWithAnExplanation() = runBlocking {
        val session = InMemorySession(authDto("user", "access", "refresh"))
        val events = AuthEventManager()
        withContext(Dispatchers.Main) {
            UpdatePasswordViewModel(
                settingsService = SettingsServiceImpl(fakeClient(session) { FakeResponse(200, """{"message":""}""") }),
                sessionManager = sessionManager(session, events = events)
            ).onAction(UpdatePasswordAction.OnSubmit)
            val event = assertIs<AuthEvent.SignedOut>(withTimeout(5_000) { events.authEvents.first() })
            assertEquals(UiRes.string.password_changed_relogin, assertIs<UiText.Resource>(event.message).id)
        }
        assertNull(session.getRefreshToken())
    }
}
