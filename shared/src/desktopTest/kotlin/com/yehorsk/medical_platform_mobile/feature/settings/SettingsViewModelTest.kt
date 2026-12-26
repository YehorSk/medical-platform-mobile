package com.yehorsk.medical_platform_mobile.feature.settings

import com.yehorsk.medical_platform_mobile.core.data.push.PushTokenManager
import com.yehorsk.medical_platform_mobile.core.data.push.PushTokenProvider
import com.yehorsk.medical_platform_mobile.feature.settings.data.SettingsServiceImpl
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsViewModel
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.authJson
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.token
import com.yehorsk.medical_platform_mobile.testing.unused
import com.yehorsk.medical_platform_mobile.testing.userJson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertEquals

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
        val applicationScope = CoroutineScope(Job() + Dispatchers.Default)
        withContext(Dispatchers.Main) {
            val viewModel = SettingsViewModel(
                sessionStorage = session,
                pinStorage = unused(),
                authService = unused(),
                settingsService = SettingsServiceImpl(client),
                pushTokenManager = PushTokenManager(session, unused(), PushTokenProvider(), applicationScope),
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
        applicationScope.cancel()
    }
}
