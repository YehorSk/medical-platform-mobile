package com.yehorsk.medical_platform_mobile.feature.appointments

import androidx.lifecycle.SavedStateHandle
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.data.network.service.ScheduleServiceImpl
import com.yehorsk.medical_platform_mobile.feature.appointments.data.AppointmentServiceImpl
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentsFilter
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.book_appointment.viewmodel.BookAppointmentAction
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.book_appointment.viewmodel.BookAppointmentViewModel
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.bodyText
import com.yehorsk.medical_platform_mobile.testing.dataOrFail
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class AppointmentsTest {

    private val session = InMemorySession(authDto("user", "access", "refresh"))

    private val appointmentWithoutCardAccess =
        """{"id":"1","patient":{"id":"p","firstName":"Jana","lastName":"N","title":"","dateOfBirth":"","gender":null,"bloodType":null},"status":"PENDING","note":"","date":"2027-01-10","time":"10:00:00","createdAt":"2026-12-20T10:00:00Z","updatedAt":"2026-12-20T10:00:00Z"}"""

    @Test
    fun doctorListLoadsWhenPatientHasNotSharedTheMedicalCard() = runBlocking {
        val service = AppointmentServiceImpl(
            fakeClient(session) {
                FakeResponse(200, """{"content":[$appointmentWithoutCardAccess],"page":0,"size":10,"hasNext":false}""")
            }
        )
        val page = service.getMyAppointments(AppointmentsFilter(), page = 0, size = 10).dataOrFail()
        assertEquals(Gender.UNKNOWN, page.content.single().patient?.gender)
    }

    @Test
    fun bookingUsesTheRouteDoctorWhenTheScheduleDidNotLoad() = runBlocking {
        val bookingBody = CompletableDeferred<String>()
        val client = fakeClient(session) { request ->
            if (request.path == "/appointments") {
                bookingBody.complete(request.bodyText)
            }
            FakeResponse(503)
        }
        withContext(Dispatchers.Main) {
            val viewModel = BookAppointmentViewModel(
                mainLogger = SilentLogger,
                connectivityObserver = ConnectivityObserver(),
                appointmentService = AppointmentServiceImpl(client),
                scheduleService = ScheduleServiceImpl(client),
                savedStateHandle = SavedStateHandle(mapOf("doctorId" to "doctor-1"))
            )
            val screen = launch { viewModel.uiState.collect {} }
            viewModel.onAction(BookAppointmentAction.OnTimeSelected("10:00"))
            viewModel.uiState.first { it.form.selectedTime != null }
            viewModel.onAction(BookAppointmentAction.OnCreateAppointmentClicked)
            assertContains(withTimeout(5_000) { bookingBody.await() }, "\"doctorId\":\"doctor-1\"")
            screen.cancel()
        }
    }
}
