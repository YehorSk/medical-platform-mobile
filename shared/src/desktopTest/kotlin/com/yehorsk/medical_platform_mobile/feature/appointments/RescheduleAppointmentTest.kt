package com.yehorsk.medical_platform_mobile.feature.appointments

import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.SavedStateHandle
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.data.network.service.ScheduleServiceImpl
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.ui.locale.ProvideAppLanguage
import com.yehorsk.medical_platform_mobile.feature.appointments.data.AppointmentServiceImpl
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.book_appointment.BookAppointmentScreenRoot
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.book_appointment.viewmodel.BookAppointmentAction
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.book_appointment.viewmodel.BookAppointmentState
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.book_appointment.viewmodel.BookAppointmentViewModel
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.bodyText
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.util.UiText
import com.yehorsk.theme.AppTheme
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

@OptIn(InternalComposeUiApi::class)
class RescheduleAppointmentTest {

    private val defaultLocale = Locale.getDefault()

    @AfterTest
    fun tearDown() = Locale.setDefault(defaultLocale)

    private val appointment =
        """{"data":{"id":"1","status":"PENDING","note":"old note","date":"2027-01-10","time":"10:00:00","createdAt":"2026-12-20T10:00:00Z","updatedAt":"2026-12-20T10:00:00Z"},"message":""}"""

    @Volatile
    private var isServerUp = true
    private val sentBodies = Channel<String>(Channel.UNLIMITED)

    private val client = fakeClient(InMemorySession(authDto("user", "access", "refresh"))) { request ->
        when {
            request.path == "/appointments/1/reschedule" -> {
                sentBodies.trySend(request.bodyText)
                FakeResponse(200, appointment)
            }
            request.path == "/appointments/1" && isServerUp -> FakeResponse(200, appointment)
            else -> FakeResponse(503)
        }
    }

    private fun viewModel() = BookAppointmentViewModel(
        mainLogger = SilentLogger,
        connectivityObserver = ConnectivityObserver(),
        appointmentService = AppointmentServiceImpl(client),
        scheduleService = ScheduleServiceImpl(client),
        savedStateHandle = SavedStateHandle(mapOf("doctorId" to "doctor-1", "appointmentId" to "1"))
    )

    private suspend fun BookAppointmentViewModel.awaitState(condition: (BookAppointmentState) -> Boolean) =
        withTimeout(5_000) { uiState.first(condition) }

    private suspend fun sentNote(): String? = withTimeout(5_000) {
        Json.parseToJsonElement(sentBodies.receive()).jsonObject["note"]?.jsonPrimitive?.contentOrNull
    }

    @Test
    fun nothingIsSentUntilTheAppointmentLoaded() = runBlocking {
        withContext(Dispatchers.Main) {
            isServerUp = false
            val viewModel = viewModel()
            assertTrue(viewModel.uiState.value.isLoadingAppointment)
            val screen = launch { viewModel.uiState.collect {} }

            viewModel.awaitState { it.loadError != null }
            viewModel.onAction(BookAppointmentAction.OnTimeSelected("11:00"))
            viewModel.onAction(BookAppointmentAction.OnCreateAppointmentClicked)

            isServerUp = true
            viewModel.onAction(BookAppointmentAction.OnRetryClicked)
            val loaded = viewModel.awaitState { it.form.appointmentId != null }
            assertEquals("old note", loaded.form.note)
            assertFalse(loaded.isLoadingAppointment)
            assertNull(loaded.loadError)
            assertTrue(sentBodies.isEmpty)
            screen.cancel()
        }
    }

    @Test
    fun noteIsSentOnlyWhenTheUserChangedIt() = runBlocking {
        withContext(Dispatchers.Main) {
            listOf<Pair<String?, String?>>(
                null to null,
                " old note " to null,
                "new note" to "new note",
                "" to ""
            ).forEach { (typed, expected) ->
                val viewModel = viewModel()
                val screen = launch { viewModel.uiState.collect {} }
                viewModel.awaitState { it.form.appointmentId != null }
                typed?.let { viewModel.onAction(BookAppointmentAction.OnNoteChanged(it)) }
                viewModel.onAction(BookAppointmentAction.OnTimeSelected("11:00"))
                viewModel.onAction(BookAppointmentAction.OnCreateAppointmentClicked)
                assertEquals(expected, sentNote(), "typed: $typed")
                screen.cancel()
            }
        }
    }

    @Test
    fun formIsShownOnlyAfterTheAppointmentLoaded() = runBlocking {
        withContext(Dispatchers.Main) {
            assertTrue("Select Date" in textsOf(BookAppointmentState()))
            assertFalse("Select Date" in textsOf(BookAppointmentState(isLoadingAppointment = true)))

            val actions = mutableListOf<BookAppointmentAction>()
            val failed = BookAppointmentState(loadError = UiText.DynamicString("No connection"))
            val texts = textsOf(failed, actions, click = "Try again")
            assertTrue("No connection" in texts)
            assertFalse("Select Date" in texts)
            assertEquals(listOf<BookAppointmentAction>(BookAppointmentAction.OnRetryClicked), actions)
        }
    }

    private suspend fun textsOf(
        state: BookAppointmentState,
        actions: MutableList<BookAppointmentAction> = mutableListOf(),
        click: String? = null
    ): List<String> {
        val scene = ImageComposeScene(420, 1200, coroutineContext = Dispatchers.Main)
        scene.setContent {
            ProvideAppLanguage(AppLanguage.ENGLISH) {
                AppTheme { BookAppointmentScreenRoot(state = state, onAction = { actions += it }) }
            }
        }
        repeat(5) {
            scene.render(it * 200_000_000L)
            delay(10)
        }
        val nodes = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }
        nodes.firstOrNull { click != null && click in it.texts() }?.config?.get(SemanticsActions.OnClick)?.action?.invoke()
        return nodes.flatMap { it.texts() }.also { scene.close() }
    }

    private fun SemanticsNode.texts() = config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }
}
