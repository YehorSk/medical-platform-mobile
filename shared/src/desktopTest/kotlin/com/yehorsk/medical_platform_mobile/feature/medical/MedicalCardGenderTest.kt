package com.yehorsk.medical_platform_mobile.feature.medical

import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.BloodType
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalCardServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.viewmodel.MedicalCardAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.viewmodel.MedicalCardViewModel
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.bodyText
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MedicalCardGenderTest {

    private val sentBody = CompletableDeferred<String>()
    private var genderOnServer = "UNKNOWN"
    private var saveResponse: FakeResponse? = null

    private fun cardResponse() = FakeResponse(
        200,
        """{"data":{"id":"c","bloodType":"A_POSITIVE","gender":"$genderOnServer","insuranceNumber":"1","dateOfBirth":"2000-01-01","createdAt":"","updatedAt":""},"message":""}"""
    )

    private fun viewModel() = MedicalCardViewModel(
        mainLogger = SilentLogger,
        connectivityObserver = ConnectivityObserver(),
        medicalCardService = MedicalCardServiceImpl(
            fakeClient(InMemorySession(authDto("user", "access", "refresh"))) { request ->
                if (request.method == "PUT") {
                    sentBody.complete(request.bodyText)
                    saveResponse ?: cardResponse()
                } else {
                    cardResponse()
                }
            }
        )
    )

    private suspend fun MedicalCardViewModel.loaded() =
        withTimeout(5_000) { uiState.first { it.medicalCard != null } }

    private suspend fun sentCard(): JsonObject =
        Json.parseToJsonElement(withTimeout(5_000) { sentBody.await() }).jsonObject

    @Test
    fun unknownGenderIsNotSentBackWhenAnotherFieldChanges() = runBlocking {
        withContext(Dispatchers.Main) {
            val viewModel = viewModel()
            assertNull(viewModel.loaded().form.gender)
            viewModel.onAction(MedicalCardAction.BloodTypeSelected(BloodType.O_NEGATIVE))
            viewModel.onAction(MedicalCardAction.OnSaveClicked)
            assertEquals(JsonNull, sentCard()["gender"])
            assertEquals("O_NEGATIVE", sentCard().getValue("bloodType").jsonPrimitive.content)
        }
    }

    @Test
    fun knownGenderIsLoadedAndSent() = runBlocking {
        genderOnServer = "MALE"
        withContext(Dispatchers.Main) {
            val viewModel = viewModel()
            assertEquals(Gender.MALE, viewModel.loaded().form.gender)
            viewModel.onAction(MedicalCardAction.GenderSelected(Gender.FEMALE))
            viewModel.onAction(MedicalCardAction.OnSaveClicked)
            assertEquals("FEMALE", sentCard().getValue("gender").jsonPrimitive.content)
        }
    }

    @Test
    fun serverErrorIsShownNextToGender() = runBlocking {
        saveResponse = FakeResponse(
            422,
            """{"status":422,"errorCode":"VALIDATION_ERROR","message":"m","errors":[{"field":"gender","message":"Please select your gender."}]}"""
        )
        withContext(Dispatchers.Main) {
            val viewModel = viewModel()
            viewModel.loaded()
            viewModel.onAction(MedicalCardAction.OnSaveClicked)
            val state = withTimeout(5_000) { viewModel.uiState.first { it.genderError.isNotBlank() } }
            assertEquals("Please select your gender.", state.genderError)
        }
    }
}
