package com.yehorsk.medical_platform_mobile.feature.medical

import androidx.compose.ui.graphics.Path
import androidx.lifecycle.SavedStateHandle
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalRecordServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyPart
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.frontBodyRegions
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.recordFormError
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectMedicalRecordViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectRecordAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectRecordEvent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectRecordState
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.bodyText
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CorrectMedicalRecordViewModelTest {

    private var record = recordJson(1, "Left knee")
    private var saveResponse = FakeResponse(200, """{"message":""}""")
    private val sent = CopyOnWriteArrayList<String>()

    private fun recordJson(version: Int, title: String) =
        """{"id":"m","title":"$title","type":"DIAGNOSIS","diagnosis":"Sprain","description":"d","recommendations":"","bodyParts":[{"bodyPart":"LEFT_KNEE","bodyRegion":"FRONT"}],"doctorId":"d","doctorName":"n","createdAt":"2026-12-10T10:00:00Z","version":$version,"status":"ACTIVE"}"""

    private fun withForm(block: suspend CorrectMedicalRecordViewModel.() -> Unit) = runBlocking {
        val client = fakeClient(InMemorySession(authDto("d", "access", "refresh"))) { request ->
            if (request.method == "PUT") {
                sent += request.bodyText
                saveResponse
            } else {
                FakeResponse(200, record)
            }
        }
        withContext(Dispatchers.Main) {
            val viewModel = CorrectMedicalRecordViewModel(
                MedicalRecordServiceImpl(client), SilentLogger, SavedStateHandle(mapOf("recordId" to "m"))
            )
            viewModel.await { it.form != null && !it.isLoading }
            viewModel.block()
        }
    }

    private suspend fun CorrectMedicalRecordViewModel.await(condition: (CorrectRecordState) -> Boolean) =
        withTimeout(5_000) { uiState.first(condition) }

    private suspend fun CorrectMedicalRecordViewModel.saveWithConflict() {
        saveResponse = FakeResponse(409, """{"errorCode":"MEDICAL_RECORD_VERSION_CONFLICT","message":""}""")
        onAction(CorrectRecordAction.OnTitleChanged("My text"))
        onAction(CorrectRecordAction.OnReasonChanged("Typo"))
        record = recordJson(2, "Changed elsewhere")
        onAction(CorrectRecordAction.OnSaveClicked)
        await { it.showConflictDialog }
    }

    @Test
    fun formIsPrefilled() = withForm {
        val form = assertNotNull(uiState.value.form)
        assertEquals("Left knee", form.title)
        assertEquals(MedicalRecordType.DIAGNOSIS, form.type)
        assertEquals("Sprain", form.diagnosis)
        assertEquals("d", form.description)
        assertEquals(listOf(BodyPart.LEFT_KNEE), form.bodyParts.map { it.part }.distinct())
    }

    @Test
    fun nothingIsSentWithoutAReason() = withForm {
        onAction(CorrectRecordAction.OnTitleChanged("Right knee"))
        onAction(CorrectRecordAction.OnSaveClicked)
        onAction(CorrectRecordAction.OnReasonChanged("x".repeat(501)))
        onAction(CorrectRecordAction.OnSaveClicked)
        assertFalse(uiState.value.isSubmitting)
        assertTrue(sent.isEmpty())
    }

    @Test
    fun savedCorrectionClosesTheScreen() = withForm {
        onAction(CorrectRecordAction.OnTitleChanged("Right knee"))
        onAction(CorrectRecordAction.OnDescriptionChanged(""))
        onAction(CorrectRecordAction.OnReasonChanged("Wrong knee"))
        onAction(CorrectRecordAction.OnSaveClicked)
        assertEquals(CorrectRecordEvent.RecordCorrected, withTimeout(5_000) { events.first() })
        assertTrue("\"title\":\"Right knee\"" in sent.single())
        assertTrue("\"description\":\"\"" in sent.single())
        assertTrue("\"expectedVersion\":1" in sent.single())
    }

    @Test
    fun conflictKeepsTheTextUntilTheDoctorLoadsTheLatestVersion() = withForm {
        saveWithConflict()
        assertEquals("My text", uiState.value.form?.title)
        onAction(CorrectRecordAction.OnKeepTextClicked)
        assertEquals("My text", uiState.value.form?.title)
        assertFalse(uiState.value.showConflictDialog)

        onAction(CorrectRecordAction.OnSaveClicked)
        await { it.showConflictDialog }
        onAction(CorrectRecordAction.OnLoadLatestClicked)
        val state = await { it.form?.version == 2 }
        assertEquals("Changed elsewhere", state.form?.title)
        assertEquals("Typo", state.reason)
        assertFalse(state.showConflictDialog)
    }

    @Test
    fun onlyRealChangesAreUnsaved() = withForm {
        assertFalse(uiState.value.hasUnsavedChanges)
        val part = uiState.value.form!!.bodyParts.first()
        val samePartDrawnAgain = part.copy(path = Path())
        onAction(CorrectRecordAction.OnBodyPartSelected(part))
        assertTrue(uiState.value.hasUnsavedChanges)
        onAction(CorrectRecordAction.OnBodyPartSelected(samePartDrawnAgain))
        assertFalse(uiState.value.hasUnsavedChanges)

        onAction(CorrectRecordAction.OnReasonChanged("Typo"))
        assertTrue(uiState.value.hasUnsavedChanges)
        onAction(CorrectRecordAction.OnReasonChanged(""))
        onAction(CorrectRecordAction.OnTitleChanged("Right knee"))
        assertTrue(uiState.value.hasUnsavedChanges)
        onAction(CorrectRecordAction.OnTitleChanged("Left knee"))
        assertFalse(uiState.value.hasUnsavedChanges)
    }

    @Test
    fun serverLimitsApplyToTheForm() {
        val parts = frontBodyRegions.take(1)
        fun check(title: Int = 1, diagnosis: Int = 1, description: Int = 0, recommendations: Int = 0) = recordFormError(
            "x".repeat(title), "x".repeat(diagnosis), "x".repeat(description), "x".repeat(recommendations), parts
        )
        assertNull(check(255, 5_000, 10_000, 10_000))
        assertNotNull(check(title = 256))
        assertNotNull(check(diagnosis = 5_001))
        assertNotNull(check(description = 10_001))
        assertNotNull(check(recommendations = 10_001))
        assertNotNull(recordFormError("x", "x", "", "", emptyList()))
    }
}
