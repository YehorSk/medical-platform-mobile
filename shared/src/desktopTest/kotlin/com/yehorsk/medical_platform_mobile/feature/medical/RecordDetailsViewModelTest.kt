package com.yehorsk.medical_platform_mobile.feature.medical

import androidx.lifecycle.SavedStateHandle
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalRecordServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordStatus
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsEvent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsViewModel
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.bodyText
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RecordDetailsViewModelTest {

    private var record = recordJson()
    private var errorMarkResponse = FakeResponse(200, """{"message":""}""")
    private val requests = CopyOnWriteArrayList<String>()
    private val bodies = CopyOnWriteArrayList<String>()

    private fun recordJson(version: Int = 1, status: String = "ACTIVE") =
        """{"id":"m","title":"t","type":"VISIT","doctorId":"author","doctorName":"n","createdAt":"2026-12-10T10:00:00Z","version":$version,"status":"$status"}"""

    private fun viewModel(userId: String, role: String): MedicalRecordDetailsViewModel {
        val session = InMemorySession(
            authDto(userId, "access", "refresh").let { it.copy(user = it.user.copy(role = role)) }
        )
        val client = fakeClient(session) { request ->
            requests += request.method
            if (request.method == "POST") {
                bodies += request.bodyText
                errorMarkResponse
            } else if (record.isEmpty()) {
                FakeResponse(404, """{"errorCode":"MEDICAL_RECORD_NOT_FOUND","message":""}""")
            } else {
                FakeResponse(200, record)
            }
        }
        return MedicalRecordDetailsViewModel(
            medicalRecordService = MedicalRecordServiceImpl(client),
            mainLogger = SilentLogger,
            connectivityObserver = ConnectivityObserver(),
            sessionStorage = session,
            savedStateHandle = SavedStateHandle(mapOf("recordId" to "m"))
        )
    }

    private suspend fun MedicalRecordDetailsViewModel.await(
        condition: (MedicalRecordDetailsState) -> Boolean
    ) = withTimeout(5_000) { uiState.first(condition) }

    private fun state(userId: String, role: String) = onMain {
        viewModel(userId, role).await { it.record != null && it.userId != null }
    }

    private fun <T> onMain(block: suspend CoroutineScope.() -> T): T =
        runBlocking { withContext(Dispatchers.Main) { block() } }

    @Test
    fun onlyTheAuthorCanChangeAnActiveRecord() {
        assertTrue(state("author", "DOCTOR").canChange)
        assertFalse(state("other", "DOCTOR").canChange)
        assertFalse(state("author", "PATIENT").canChange)
        record = recordJson(status = "ENTERED_IN_ERROR")
        assertFalse(state("author", "DOCTOR").canChange)
        record = recordJson(status = "SOMETHING_NEW")
        assertFalse(state("author", "DOCTOR").canChange)
    }

    @Test
    fun onlyPatientsCanExportAndNotAWithdrawnRecord() {
        assertTrue(state("patient", "PATIENT").canExport)
        assertFalse(state("author", "DOCTOR").canExport)
        record = recordJson(status = "ENTERED_IN_ERROR")
        assertFalse(state("patient", "PATIENT").canExport)
    }

    @Test
    fun historyIsOfferedOnlyAfterACorrection() {
        assertFalse(state("patient", "PATIENT").hasHistory)
        record = recordJson(version = 2)
        assertTrue(state("patient", "PATIENT").hasHistory)
    }

    @Test
    fun errorMarkNeedsAReasonWithinTheLimit() = onMain {
        val viewModel = viewModel("author", "DOCTOR")
        viewModel.await { it.canChange }
        viewModel.onAction(MedicalRecordDetailsAction.OnMarkErrorClicked)
        assertFalse(viewModel.await { it.showMarkErrorDialog }.canMarkError)
        viewModel.onAction(MedicalRecordDetailsAction.OnMarkErrorConfirmed)
        viewModel.onAction(MedicalRecordDetailsAction.OnErrorReasonChanged("x".repeat(501)))
        viewModel.onAction(MedicalRecordDetailsAction.OnMarkErrorConfirmed)
        assertFalse(viewModel.await { it.errorReason.length == 501 }.canMarkError)
        viewModel.onAction(MedicalRecordDetailsAction.OnErrorReasonChanged("x".repeat(500)))
        assertTrue(viewModel.await { it.errorReason.length == 500 }.canMarkError)
        assertFalse("POST" in requests)
    }

    @Test
    fun errorMarkShowsTheWithdrawnRecordAndReportsTheChange() = onMain {
        record = recordJson(version = 3)
        val viewModel = viewModel("author", "DOCTOR")
        viewModel.await { it.canChange }
        viewModel.onAction(MedicalRecordDetailsAction.OnMarkErrorClicked)
        viewModel.onAction(MedicalRecordDetailsAction.OnErrorReasonChanged("Wrong patient"))
        record = recordJson(version = 3, status = "ENTERED_IN_ERROR")
        viewModel.onAction(MedicalRecordDetailsAction.OnMarkErrorConfirmed)
        val state = viewModel.await { it.record?.status == MedicalRecordStatus.ENTERED_IN_ERROR }
        assertFalse(state.showMarkErrorDialog)
        assertEquals("", state.errorReason)
        assertTrue("\"expectedVersion\":3" in bodies.single())
        assertEquals(MedicalRecordDetailsEvent.RecordChanged, withTimeout(5_000) { viewModel.events.first() })
    }

    @Test
    fun conflictReloadsTheRecordAndKeepsTheReason() = onMain {
        errorMarkResponse = FakeResponse(409, """{"errorCode":"MEDICAL_RECORD_VERSION_CONFLICT","message":""}""")
        val viewModel = viewModel("author", "DOCTOR")
        viewModel.await { it.canChange }
        viewModel.onAction(MedicalRecordDetailsAction.OnMarkErrorClicked)
        viewModel.onAction(MedicalRecordDetailsAction.OnErrorReasonChanged("Wrong patient"))
        record = recordJson(version = 2)
        viewModel.onAction(MedicalRecordDetailsAction.OnMarkErrorConfirmed)
        val state = viewModel.await { it.record?.version == 2 }
        assertTrue(state.canChange)
        assertFalse(state.showMarkErrorDialog)
        assertEquals("Wrong patient", state.errorReason)
    }

    @Test
    fun returningToTheScreenShowsTheCorrection() = onMain {
        val viewModel = viewModel("author", "DOCTOR")
        viewModel.onAction(MedicalRecordDetailsAction.OnScreenStarted)
        viewModel.await { it.record != null }
        delay(50)
        assertEquals(1, requests.size)
        record = recordJson(version = 2)
        viewModel.onAction(MedicalRecordDetailsAction.OnScreenStarted)
        assertEquals(2, viewModel.await { it.record?.version == 2 }.record?.version)
    }

    @Test
    fun recordDisappearsWhenAccessIsLost() = onMain {
        val viewModel = viewModel("other", "DOCTOR")
        val collector = launch { viewModel.uiState.collect {} }
        viewModel.await { it.record != null }
        delay(50)
        record = ""
        viewModel.onAction(MedicalRecordDetailsAction.OnScreenStarted)
        assertNull(viewModel.await { it.record == null }.record)
        collector.cancel()
    }
}
