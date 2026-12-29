package com.yehorsk.medical_platform_mobile.feature.auth

import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.domain.repository.SettingsStorage
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.auth.data.AuthServiceImpl
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.viewmodel.RegisterAction
import com.yehorsk.medical_platform_mobile.feature.auth.presentation.register.viewmodel.RegisterScreenViewModel
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.bodyText
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.unused
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RegisterGenderTest {

    private val sentBody = CompletableDeferred<String>()
    private var response = FakeResponse(200, """{"message":""}""")

    private fun viewModel(): RegisterScreenViewModel {
        val settings = object : SettingsStorage by unused() {
            override fun observeLanguage() = flowOf(AppLanguage.ENGLISH)
        }
        val client = fakeClient(InMemorySession()) { request ->
            sentBody.complete(request.bodyText)
            response
        }
        return RegisterScreenViewModel(AuthServiceImpl(client, settings, unused()), settings).apply {
            onAction(RegisterAction.UpdateTermsAccepted(true))
        }
    }

    @Test
    fun patientCannotRegisterWithoutGender() {
        val viewModel = viewModel()
        assertFalse(viewModel.uiState.value.isEntryValid)
        viewModel.onAction(RegisterAction.UpdateGender(Gender.MALE))
        assertTrue(viewModel.uiState.value.isEntryValid)
    }

    @Test
    fun doctorDoesNotNeedGender() {
        val viewModel = viewModel()
        viewModel.onAction(RegisterAction.UpdateRole(UserRole.DOCTOR.name))
        assertTrue(viewModel.uiState.value.isEntryValid)
        viewModel.onAction(RegisterAction.UpdateRole(UserRole.PATIENT.name))
        assertFalse(viewModel.uiState.value.isEntryValid)
    }

    @Test
    fun chosenGenderIsSent() = runBlocking {
        withContext(Dispatchers.Main) {
            val viewModel = viewModel()
            viewModel.onAction(RegisterAction.UpdateGender(Gender.FEMALE))
            viewModel.onAction(RegisterAction.OnRegisterClicked)
            val body = Json.parseToJsonElement(withTimeout(5_000) { sentBody.await() }).jsonObject
            assertEquals("FEMALE", body.getValue("gender").jsonPrimitive.content)
        }
    }

    @Test
    fun serverErrorIsShownNextToGender() = runBlocking {
        response = FakeResponse(
            422,
            """{"status":422,"errorCode":"VALIDATION_ERROR","message":"m","errors":[{"field":"gender","message":"Please select your gender."}]}"""
        )
        withContext(Dispatchers.Main) {
            val viewModel = viewModel()
            viewModel.onAction(RegisterAction.UpdateGender(Gender.FEMALE))
            viewModel.onAction(RegisterAction.OnRegisterClicked)
            val errors = withTimeout(5_000) {
                viewModel.uiState.first { it.registerFormErrors.message.isNotBlank() }
            }.registerFormErrors
            assertEquals("Please select your gender.", errors.gender)
        }
    }
}
