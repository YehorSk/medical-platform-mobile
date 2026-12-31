package com.yehorsk.medical_platform_mobile.core.ui.components.dialogs

import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.data.network.service.ScheduleServiceImpl
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.MainScaffold
import com.yehorsk.medical_platform_mobile.core.ui.locale.ProvideAppLanguage
import com.yehorsk.medical_platform_mobile.feature.appointments.data.AppointmentServiceImpl
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.book_appointment.BookAppointmentScreen
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.book_appointment.viewmodel.BookAppointmentAction
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.book_appointment.viewmodel.BookAppointmentViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalCardServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalRecordServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.MedicalCardScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.viewmodel.MedicalCardAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.viewmodel.MedicalCardViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.CorrectMedicalRecordScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectMedicalRecordViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectRecordAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.CreateMedicalRecordScreen
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.viewmodel.CreateMedicalRecordViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.viewmodel.CreateRecordAction
import com.yehorsk.medical_platform_mobile.feature.settings.data.SettingsServiceImpl
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.ProfileScreen
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.DoctorScheduleScreen
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel.DoctorScheduleAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel.DoctorScheduleViewModel
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsViewModel
import com.yehorsk.medical_platform_mobile.navigation.Graph
import com.yehorsk.medical_platform_mobile.navigation.Screen
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import com.yehorsk.medical_platform_mobile.testing.path
import com.yehorsk.medical_platform_mobile.testing.sessionManager
import com.yehorsk.medical_platform_mobile.testing.unused
import com.yehorsk.medical_platform_mobile.testing.userJson
import com.yehorsk.theme.AppTheme
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

private const val DISCARD_QUESTION = "Discard changes?"
private const val SAVING_QUESTION = "Still saving"

@OptIn(InternalComposeUiApi::class)
class DiscardChangesGuardTest {

    private val defaultLocale = Locale.getDefault()

    @AfterTest
    fun tearDown() = Locale.setDefault(defaultLocale)

    private class TestApp(width: Int, form: @Composable (goBack: () -> Unit) -> Unit) :
        LifecycleOwner, ViewModelStoreOwner, NavigationEventDispatcherOwner {
        override val lifecycle = LifecycleRegistry(this).apply { currentState = Lifecycle.State.RESUMED }
        override val viewModelStore = ViewModelStore()
        override val navigationEventDispatcher = NavigationEventDispatcher()
        private val backInput = DirectNavigationEventInput().also { navigationEventDispatcher.addInput(it) }
        lateinit var navController: NavHostController
        private var time = 0L

        val scene = ImageComposeScene(width, 1200, coroutineContext = Dispatchers.Main).apply {
            setContent {
                CompositionLocalProvider(
                    LocalLifecycleOwner provides this@TestApp,
                    LocalViewModelStoreOwner provides this@TestApp,
                    LocalNavigationEventDispatcherOwner provides this@TestApp
                ) {
                    ProvideAppLanguage(AppLanguage.ENGLISH) {
                        AppTheme {
                            navController = rememberNavController()
                            MainScaffold(
                                navController = navController,
                                snackbarHostState = SnackbarHostState(),
                                userRole = UserRole.DOCTOR,
                                screenContent = {
                                    NavHost(navController, startDestination = Graph.Doctor as Graph) {
                                        navigation<Graph.Authentication>(startDestination = Screen.Login) {
                                            composable<Screen.Login> { }
                                        }
                                        navigation<Graph.Doctor>(startDestination = Screen.Home) {
                                            composable<Screen.Home> { }
                                            composable<Screen.Chat> { }
                                            composable<Screen.Profile> { form { navController.popBackStack() } }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        suspend fun settle() = repeat(10) {
            time += 200_000_000L
            scene.render(time)
            delay(20)
        }

        suspend fun openForm() {
            navController.navigate(Screen.Profile)
            settle()
        }

        suspend fun pressBack() {
            backInput.backCompleted()
            settle()
        }

        private fun nodes() = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }

        private fun SemanticsNode.texts() = config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text }

        private suspend fun SemanticsNode.click() {
            config[SemanticsActions.OnClick].action!!.invoke()
            settle()
        }

        suspend fun click(text: String) = nodes()
            .first { text in it.texts() && it.config.getOrNull(SemanticsActions.OnClick) != null }
            .click()

        suspend fun clickTopArrow() = nodes()
            .filter { it.config.getOrNull(SemanticsActions.OnClick) != null }
            .minBy { it.boundsInRoot.top + it.boundsInRoot.left }
            .click()

        fun question(): String? = nodes().flatMap { it.texts() }
            .singleOrNull { it == DISCARD_QUESTION || it == SAVING_QUESTION }

        fun isFormOpen() = navController.currentDestination!!.hasRoute<Screen.Profile>()
        fun isHomeOpen() = navController.currentDestination!!.hasRoute<Screen.Home>()
        fun isChatOpen() = navController.currentDestination!!.hasRoute<Screen.Chat>()
    }

    private fun withApp(
        width: Int = 900,
        form: @Composable (goBack: () -> Unit) -> Unit,
        block: suspend TestApp.() -> Unit
    ) = runBlocking {
        withContext(Dispatchers.Main) {
            val app = TestApp(width, form)
            app.settle()
            app.block()
            app.scene.close()
        }
    }

    private var hasUnsavedChanges by mutableStateOf(false)
    private var isSaving by mutableStateOf(false)

    private fun withSimpleForm(block: suspend TestApp.() -> Unit) = withApp(
        form = { goBack ->
            val leave = rememberDiscardChangesGuard(hasUnsavedChanges, isSaving, onLeave = goBack)
            TextButton(onClick = leave) { Text("Arrow") }
        },
        block = block
    )

    private val waysToLeave = listOf<Pair<suspend TestApp.() -> Unit, TestApp.() -> Boolean>>(
        Pair({ click("Arrow") }, { isHomeOpen() }),
        Pair({ pressBack() }, { isHomeOpen() }),
        Pair({ click("Chat") }, { isChatOpen() })
    )

    @Test
    fun unchangedFormClosesWithoutAQuestion() = withSimpleForm {
        waysToLeave.forEach { (leave, hasLeft) ->
            openForm()
            leave()
            assertEquals(null, question())
            assertTrue(hasLeft())
        }
    }

    @Test
    fun changedFormAsksForEveryWayToLeave() = withSimpleForm {
        waysToLeave.forEach { (leave, hasLeft) ->
            hasUnsavedChanges = true
            openForm()
            leave()
            assertEquals(DISCARD_QUESTION, question())
            assertTrue(isFormOpen())

            click("Keep editing")
            assertEquals(null, question())
            assertTrue(isFormOpen())

            leave()
            click("Discard")
            assertEquals(null, question())
            assertTrue(hasLeft())
        }
    }

    @Test
    fun questionFollowsTheSave() = withSimpleForm {
        hasUnsavedChanges = true
        isSaving = true
        openForm()
        pressBack()
        assertEquals(SAVING_QUESTION, question())

        isSaving = false
        settle()
        assertEquals(DISCARD_QUESTION, question())

        hasUnsavedChanges = false
        settle()
        assertEquals(null, question())
        assertTrue(isFormOpen())
        pressBack()
        assertTrue(isHomeOpen())
    }

    @Test
    fun questionIsNotShownAboveThePin() = withSimpleForm {
        hasUnsavedChanges = true
        openForm()
        pressBack()
        assertEquals(DISCARD_QUESTION, question())

        navController.navigate(Screen.Login)
        settle()
        assertEquals(null, question())

        navController.popBackStack()
        settle()
        assertEquals(null, question())
        pressBack()
        assertEquals(DISCARD_QUESTION, question())
    }

    private val appointment =
        """{"data":{"id":"1","patient":{"id":"p","firstName":"Jana","lastName":"N","title":"","dateOfBirth":"","gender":null,"bloodType":null},"status":"PENDING","note":"old note","date":"2027-01-10","time":"10:00:00","createdAt":"2026-12-20T10:00:00Z","updatedAt":"2026-12-20T10:00:00Z"},"message":""}"""
    private val record =
        """{"id":"m","title":"Knee","type":"DIAGNOSIS","diagnosis":"Sprain","description":"d","recommendations":"","bodyParts":[{"bodyPart":"LEFT_KNEE","bodyRegion":"FRONT"}],"doctorId":"d","doctorName":"n","createdAt":"2026-12-10T10:00:00Z","version":1,"status":"ACTIVE"}"""
    private val medicalCard =
        """{"data":{"id":"c","bloodType":"A_POSITIVE","gender":"UNKNOWN","insuranceNumber":"1","dateOfBirth":"2000-01-01","createdAt":"","updatedAt":""},"message":""}"""
    private val schedule =
        """{"data":{"doctor":{"id":"doctor-1","licenseNumber":"L1","createdAt":"2026-12-01T10:00:00Z","user":${userJson("doctor")},"specialization":{"id":"s","name":"CARDIOLOGY"}},"daySchedule":[{"weekday":"MONDAY","startTime":"08:00:00","endTime":"16:00:00","lunchStart":null,"lunchEnd":null,"isWorkingDay":true,"slotDurationMinutes":30,"breakBetweenMinutes":0}]},"message":""}"""

    private val session = InMemorySession(authDto("user", "access", "refresh"))
    private val client = fakeClient(session) { request ->
        when {
            request.path.startsWith("/appointments/") -> FakeResponse(200, appointment)
            request.path.startsWith("/schedules/") -> FakeResponse(200, schedule)
            request.path == "/medical-cards/me" -> FakeResponse(200, medicalCard)
            else -> FakeResponse(200, record)
        }
    }

    private class Form(
        val isLoaded: () -> Boolean,
        val edit: () -> Unit,
        val content: @Composable (goBack: () -> Unit) -> Unit
    )

    private fun createRecord() = CreateMedicalRecordViewModel(
        SilentLogger, ConnectivityObserver(), AppointmentServiceImpl(client), MedicalRecordServiceImpl(client),
        SavedStateHandle(mapOf("appointmentId" to "1"))
    ).let { viewModel ->
        Form(
            isLoaded = { viewModel.uiState.value.form.patientId == "p" },
            edit = { viewModel.onAction(CreateRecordAction.OnTitleUpdated("typed")) },
            content = { CreateMedicalRecordScreen(viewModel, goBack = it, onRecordCreatedSuccessfully = {}) }
        )
    }

    private fun correctRecord() = CorrectMedicalRecordViewModel(
        MedicalRecordServiceImpl(client), SilentLogger, SavedStateHandle(mapOf("recordId" to "m"))
    ).let { viewModel ->
        Form(
            isLoaded = { viewModel.uiState.value.form != null },
            edit = { viewModel.onAction(CorrectRecordAction.OnTitleChanged("typed")) },
            content = {
                CorrectMedicalRecordScreen(viewModel = viewModel, onGoBackClicked = it, onRecordCorrected = {})
            }
        )
    }

    private fun medicalCard() = MedicalCardViewModel(
        SilentLogger, ConnectivityObserver(), MedicalCardServiceImpl(client)
    ).let { viewModel ->
        Form(
            isLoaded = { viewModel.uiState.value.medicalCard != null },
            edit = { viewModel.onAction(MedicalCardAction.InsurancePolicyMemberIdChanged("typed")) },
            content = { MedicalCardScreen(viewModel = viewModel, onGoBackClicked = it) }
        )
    }

    private fun profile() = SettingsViewModel(
        sessionStorage = session,
        sessionManager = sessionManager(session),
        authService = unused(),
        settingsService = SettingsServiceImpl(client),
        doctorService = unused(),
        scheduleService = unused(),
        specializationService = unused()
    ).let { viewModel ->
        Form(
            isLoaded = { viewModel.uiState.value.user != null },
            edit = { viewModel.onAction(SettingsAction.UpdatePhone("123")) },
            content = { ProfileScreen(viewModel = viewModel, onGoBackClicked = it) }
        )
    }

    private fun doctorSchedule() = DoctorScheduleViewModel(ScheduleServiceImpl(client)).let { viewModel ->
        Form(
            isLoaded = { viewModel.state.value.run { !isLoading && loadError == null } },
            edit = {
                val day = viewModel.state.value.schedule.first()
                viewModel.onAction(DoctorScheduleAction.DayChanged(day.copy(slotDurationMinutes = 45)))
            },
            content = { DoctorScheduleScreen(viewModel = viewModel, onGoBackClicked = it) }
        )
    }

    private fun booking(appointmentId: String?) = BookAppointmentViewModel(
        SilentLogger, ConnectivityObserver(), AppointmentServiceImpl(client), ScheduleServiceImpl(client),
        SavedStateHandle(mapOf("doctorId" to "doctor-1", "appointmentId" to appointmentId))
    ).let { viewModel ->
        Form(
            isLoaded = {
                viewModel.uiState.value.run { doctor != null && form.appointmentId == appointmentId }
            },
            edit = { viewModel.onAction(BookAppointmentAction.OnDateSelected("2027-02-01")) },
            content = {
                BookAppointmentScreen(viewModel = viewModel, onGoBackClicked = it, goToAppointmentsScreen = {})
            }
        )
    }

    private fun checkForm(create: () -> Form) {
        var form by mutableStateOf<Form?>(null)
        withApp(width = 420, form = { goBack -> form?.content?.invoke(goBack) }) {
            suspend fun openLoadedForm(): Form {
                val opened = create()
                form = opened
                openForm()
                repeat(20) { if (!opened.isLoaded()) settle() }
                assertTrue(opened.isLoaded())
                return opened
            }

            openLoadedForm()
            pressBack()
            assertEquals(null, question())
            assertTrue(isHomeOpen())

            openLoadedForm().edit()
            settle()
            clickTopArrow()
            assertEquals(DISCARD_QUESTION, question())
            click("Keep editing")
            assertTrue(isFormOpen())
            pressBack()
            assertEquals(DISCARD_QUESTION, question())
            click("Discard")
            assertFalse(isFormOpen())
        }
    }

    @Test
    fun createRecordFormAsks() = checkForm { createRecord() }

    @Test
    fun correctRecordFormAsks() = checkForm { correctRecord() }

    @Test
    fun medicalCardFormAsks() = checkForm { medicalCard() }

    @Test
    fun profileFormAsks() = checkForm { profile() }

    @Test
    fun doctorScheduleFormAsks() = checkForm { doctorSchedule() }

    @Test
    fun newBookingAsks() = checkForm { booking(appointmentId = null) }

    @Test
    fun rescheduleAsks() = checkForm { booking(appointmentId = "1") }
}
