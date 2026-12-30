package com.yehorsk.medical_platform_mobile.feature.auth

import com.yehorsk.medical_platform_mobile.core.util.DataError
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.lifecycle.SavedStateHandle
import com.yehorsk.medical_platform_mobile.core.data.datastore.PinDataStore
import com.yehorsk.medical_platform_mobile.core.data.datastore.PinHasher
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLifecycleObserver
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLockManager
import com.yehorsk.medical_platform_mobile.core.util.AuthEvent
import com.yehorsk.medical_platform_mobile.core.util.AuthEventManager
import com.yehorsk.medical_platform_mobile.feature.auth.data.AuthServiceImpl
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthAction
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthEvent
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthScreenViewModel
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthState
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel.LocalAuthType
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemoryPreferences
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.sessionManager
import com.yehorsk.medical_platform_mobile.testing.unused
import com.yehorsk.medical_platform_mobile.testing.userJson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.Request
import kotlin.io.encoding.Base64
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LocalAuthScreenViewModelTest {

    private val scope = CoroutineScope(Job() + Dispatchers.Default)
    private val session = InMemorySession(authDto("user", "access", "refresh"))
    private val preferences = InMemoryPreferences()
    private val pinStorage = PinDataStore(preferences, SilentLogger)
    private val authEvents = AuthEventManager()
    private val sessionManager = sessionManager(session, pinStorage, events = authEvents)

    @AfterTest
    fun tearDown() = scope.cancel()

    @Test
    fun newPinNeedsSixDigits() = withViewModel {
        await { it.localAuthType == LocalAuthType.CREATE_PIN }
        onAction(LocalAuthAction.OnPinChanged("72941"))
        assertFalse(uiState.value.isFormValid)

        onAction(LocalAuthAction.OnPinChanged("729416"))
        assertTrue(uiState.value.isFormValid)
        onAction(LocalAuthAction.OnCheckPinClicked)
        await { it.localAuthType == LocalAuthType.CONFIRM_PIN }
        onAction(LocalAuthAction.OnConfirmPinChanged("729416"))
        onAction(LocalAuthAction.OnCheckPinClicked)

        assertEquals(LocalAuthEvent.Success, withTimeout(5_000) { events.first() })
        assertTrue(pinStorage.verifyPin("user", "729416"))
    }

    @Test
    fun differentPinsStartOverWithAnError() = withViewModel {
        await { it.localAuthType == LocalAuthType.CREATE_PIN }
        onAction(LocalAuthAction.OnPinChanged("729416"))
        onAction(LocalAuthAction.OnCheckPinClicked)
        await { it.localAuthType == LocalAuthType.CONFIRM_PIN }
        onAction(LocalAuthAction.OnConfirmPinChanged("729417"))
        assertTrue(uiState.value.isFormValid)
        onAction(LocalAuthAction.OnCheckPinClicked)

        val state = await { it.error != null }
        assertEquals(LocalAuthType.CREATE_PIN, state.localAuthType)
        assertEquals("" to "", state.pinCode to state.pinCodeConfirm)
        assertFalse(pinStorage.hasPin("user"))
    }

    @Test
    fun existingFourDigitPinStillUnlocks() {
        runBlocking { saveOldPin("7294") }
        withViewModel {
            await { it.localAuthType == LocalAuthType.ENTER_PIN }
            onAction(LocalAuthAction.OnPinChanged("7294"))
            assertTrue(uiState.value.isFormValid)
            onAction(LocalAuthAction.OnCheckPinClicked)
            assertEquals(LocalAuthEvent.Success, withTimeout(5_000) { events.first() })
        }
    }

    @Test
    fun wrongPinClearsTheField() {
        runBlocking { pinStorage.setPin("user", "729416") }
        withViewModel {
            await { it.localAuthType == LocalAuthType.ENTER_PIN }
            onAction(LocalAuthAction.OnPinChanged("111222"))
            onAction(LocalAuthAction.OnCheckPinClicked)
            val state = await { it.error != null }
            assertEquals("", state.pinCode)
            assertFalse(state.isFormValid)
            assertNotNull(state.error)
            assertEquals(1, pinStorage.getFailedAttempts())
        }
    }

    @Test
    fun storageRejectsAShortNewPin() {
        runBlocking {
            assertFailsWith<IllegalArgumentException> { pinStorage.setPin("user", "7294") }
            assertFalse(pinStorage.hasPin("user"))
        }
    }

    @Test
    fun tooManyWrongPinsSignOut() {
        runBlocking { pinStorage.setPin("user", "729416") }
        withViewModel {
            await { it.localAuthType == LocalAuthType.ENTER_PIN }
            repeat(5) { attempt ->
                onAction(LocalAuthAction.OnPinChanged("111222"))
                onAction(LocalAuthAction.OnCheckPinClicked)
                if (attempt < 4) await { it.pinCode.isEmpty() }
            }
            assertEquals(AuthEvent.SignedOut(null), withTimeout(5_000) { authEvents.authEvents.first() })
            assertNull(session.getRefreshToken())
            assertFalse(pinStorage.hasPin("user"))
        }
    }

    @Test
    fun rejectedRefreshSignsOut() {
        runBlocking { pinStorage.setPin("user", "729416") }
        withViewModel(respond = { FakeResponse(401) }) {
            withTimeout(5_000) { authEvents.authEvents.first() }
            assertNull(session.getRefreshToken())
            assertFalse(pinStorage.hasPin("user"))
        }
    }

    @Test
    fun failedRefreshKeepsTheSessionAndThePin() {
        runBlocking { pinStorage.setPin("user", "729416") }
        mapOf(
            429 to DataError.Remote.Status.TOO_MANY_REQUESTS,
            503 to DataError.Remote.Status.SERVER_ERROR
        ).forEach { (status, error) ->
            withViewModel(respond = { FakeResponse(if (it.path == "/auth/refresh") status else 401) }) {
                assertEquals(error, await { it.sessionCheckError != null }.sessionCheckError)
                assertEquals("refresh", session.getRefreshToken())
                assertTrue(pinStorage.hasPin("user"))
            }
        }
    }

    private fun withViewModel(
        respond: (Request) -> FakeResponse = { FakeResponse(200, """{"data":${userJson("user")},"message":""}""") },
        block: suspend LocalAuthScreenViewModel.() -> Unit
    ) = runBlocking {
        withContext(Dispatchers.Main) {
            LocalAuthScreenViewModel(
                pinStorage = pinStorage,
                mainLogger = SilentLogger,
                authService = AuthServiceImpl(
                    httpClient = fakeClient(session, sessionManager, respond = respond),
                    settingsStorage = unused(),
                    deviceIdStorage = unused()
                ),
                sessionStorage = session,
                sessionManager = sessionManager,
                appLockManager = AppLockManager(AppLifecycleObserver(), session, scope),
                savedStateHandle = SavedStateHandle(mapOf("userId" to "user", "userRole" to "\"PATIENT\""))
            ).block()
        }
    }

    private suspend fun LocalAuthScreenViewModel.await(
        condition: (LocalAuthState) -> Boolean
    ): LocalAuthState = withTimeout(5_000) { uiState.first(condition) }

    private suspend fun saveOldPin(pin: String) {
        val salt = PinHasher.generateSalt()
        preferences.edit {
            it[stringPreferencesKey("KEY_PIN_ACCOUNT_ID")] = "user"
            it[stringPreferencesKey("KEY_PIN_SALT")] = Base64.encode(salt)
            it[stringPreferencesKey("KEY_PIN_HASH")] = Base64.encode(PinHasher.hash(pin, salt))
        }
    }
}
