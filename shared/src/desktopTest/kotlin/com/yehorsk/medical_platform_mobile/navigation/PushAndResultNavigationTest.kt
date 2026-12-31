package com.yehorsk.medical_platform_mobile.navigation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.ImageComposeScene
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLifecycleObserver
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLockManager
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.data.push.PendingPushNavigation
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.domain.push.PushTarget
import com.yehorsk.medical_platform_mobile.feature.medical.data.service.MedicalRecordServiceImpl
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel.ExportsAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel.ExportsViewModel
import com.yehorsk.medical_platform_mobile.navigation.navTypes.serializableType
import com.yehorsk.medical_platform_mobile.testing.FakeResponse
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.SilentLogger
import com.yehorsk.medical_platform_mobile.testing.authDto
import com.yehorsk.medical_platform_mobile.testing.fakeClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlin.reflect.typeOf
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PushAndResultNavigationTest {

    private val scope = CoroutineScope(Job() + Dispatchers.Default)

    @AfterTest
    fun tearDown() = scope.cancel()

    private class HandleHolder(val handle: SavedStateHandle) : ViewModel()

    private class App(scope: CoroutineScope, start: Graph) : LifecycleOwner, ViewModelStoreOwner {
        val pending = PendingPushNavigation()
        val lockManager = AppLockManager(
            AppLifecycleObserver(),
            InMemorySession(authDto("user", "access", "refresh")),
            scope
        )
        override val lifecycle = LifecycleRegistry(this).apply { currentState = Lifecycle.State.RESUMED }
        override val viewModelStore = ViewModelStore()
        lateinit var navController: NavHostController
        var openRecordId: String? = null
        var recordScreenStarts = 0
        var reportedChanges = 0
        var openAppointmentId: String? = null
        var exportIds = emptyList<String>()
        private val exportsClient = fakeClient(InMemorySession(authDto("user", "access", "refresh"))) {
            val exports = listOf("1", "2").joinToString { id ->
                """{"id":"$id","status":"READY","medicalRecordId":"m","createdAt":"2026-12-10T10:00:00Z"}"""
            }
            FakeResponse(200, """{"data":{"content":[$exports],"page":0,"size":20,"hasNext":false},"message":""}""")
        }
        private var time = 0L

        val scene = ImageComposeScene(400, 800, coroutineContext = Dispatchers.Main).apply {
            setContent {
                CompositionLocalProvider(
                    LocalLifecycleOwner provides this@App,
                    LocalViewModelStoreOwner provides this@App
                ) {
                    navController = rememberNavController()
                    NavHost(navController, startDestination = start) {
                        navigation<Graph.Authentication>(startDestination = Screen.Login) {
                            composable<Screen.Login> { }
                            composable<Screen.LocalAuth>(
                                typeMap = mapOf(typeOf<UserRole>() to serializableType<UserRole>())
                            ) { }
                        }
                        navigation<Graph.Patient>(startDestination = Screen.Home) {
                            composable<Screen.Home> { }
                            composable<Screen.PatientMedicalRecords> { entry ->
                                NavigationResultEffect<Boolean>(entry, RECORD_CHANGED_RESULT) { reportedChanges++ }
                            }
                            composable<Screen.PatientMedicalRecordDetails> {
                                LifecycleEventEffect(Lifecycle.Event.ON_START) { recordScreenStarts++ }
                                openRecordId = viewModel { HandleHolder(createSavedStateHandle()) }.handle["recordId"]
                            }
                            composable<Screen.AppointmentDetails> {
                                openAppointmentId =
                                    viewModel { HandleHolder(createSavedStateHandle()) }.handle["appointmentId"]
                            }
                            composable<Screen.PatientExports> { entry ->
                                val exports = viewModel {
                                    ExportsViewModel(
                                        MedicalRecordServiceImpl(exportsClient),
                                        SilentLogger,
                                        ConnectivityObserver()
                                    )
                                }
                                NavigationResultEffect<String>(entry, DELETED_EXPORT_RESULT) {
                                    exports.onAction(ExportsAction.OnExportDeleted(it))
                                }
                                val state by exports.uiState.collectAsStateWithLifecycle()
                                exportIds = state.exports.map { it.id }
                            }
                            composable<Screen.PatientExportDetails> { }
                        }
                        navigation<Graph.Doctor>(startDestination = Screen.MyPatients) {
                            composable<Screen.MyPatients> { }
                            composable<Screen.DoctorMedicalRecordDetails> { }
                        }
                    }
                    PushNavigationEffect(
                        navController = navController,
                        isCheckingAuth = false,
                        isLoggedIn = true,
                        pendingPushNavigation = pending,
                        appLockManager = lockManager
                    )
                }
            }
        }

        suspend fun settle() = repeat(10) {
            time += 200_000_000L
            scene.render(time)
            delay(20)
        }

        suspend fun settleUntil(condition: () -> Boolean) = withTimeout(10_000) {
            while (!condition()) settle()
        }
    }

    private fun withApp(start: Graph = Graph.Patient, block: suspend App.() -> Unit) = runBlocking {
        withContext(Dispatchers.Main) {
            val app = App(scope, start)
            app.settle()
            app.lockManager.markUnlocked()
            app.block()
            app.scene.close()
        }
    }

    @Test
    fun tappedPushOpensAnotherRecordWhileOneIsOpen() = withApp {
        navController.navigate(Screen.PatientMedicalRecordDetails("a"))
        settle()
        pending.set(PushTarget.MedicalRecord("b"))
        settle()
        assertEquals("b", openRecordId)
    }

    @Test
    fun tappedPushReloadsTheOpenRecordInsteadOfOpeningItTwice() = withApp {
        navController.navigate(Screen.PatientMedicalRecordDetails("a"))
        settle()
        val startsBefore = recordScreenStarts
        pending.set(PushTarget.MedicalRecord("a"))
        settle()
        assertTrue(recordScreenStarts > startsBefore)
        navController.popBackStack()
        settle()
        assertTrue(navController.currentDestination!!.hasRoute<Screen.Home>())
    }

    @Test
    fun tappedPushOpensAnotherAppointmentWhileOneIsOpen() = withApp {
        navController.navigate(Screen.AppointmentDetails("a"))
        settle()
        pending.set(PushTarget.Appointment("b"))
        settle()
        assertEquals("b", openAppointmentId)
        navController.popBackStack()
        settle()
        assertEquals("a", openAppointmentId)
    }

    @Test
    fun tappedPushWaitsForThePinAndOpensAboveTheLockedScreen() = withApp {
        navController.navigate(Screen.AppointmentDetails("a"))
        settle()
        navController.navigateToLocalAuth(userId = "user", userRole = UserRole.PATIENT)
        settle()
        pending.set(PushTarget.Appointment("b"))
        settle()
        assertTrue(navController.currentDestination!!.hasRoute<Screen.LocalAuth>())
        assertEquals(PushTarget.Appointment("b"), pending.target.value)

        navController.openAfterUnlock(UserRole.PATIENT)
        settle()
        assertEquals("b", openAppointmentId)
        navController.popBackStack()
        settle()
        assertEquals("a", openAppointmentId)
    }

    @Test
    fun tappedPushDoesNotOpenTheSameAppointmentTwice() = withApp {
        navController.navigate(Screen.AppointmentDetails("a"))
        settle()
        pending.set(PushTarget.Appointment("a"))
        settle()
        assertEquals(null, pending.target.value)
        navController.popBackStack()
        settle()
        assertTrue(navController.currentDestination!!.hasRoute<Screen.Home>())
    }

    @Test
    fun deletedExportLeavesTheList() = withApp {
        navController.navigate(Screen.PatientExports)
        settleUntil { exportIds == listOf("1", "2") }
        navController.navigate(Screen.PatientExportDetails("1"))
        settle()
        navController.setResult(DELETED_EXPORT_RESULT, "1")
        navController.popBackStack()
        settle()
        assertEquals(listOf("2"), exportIds)
    }

    @Test
    fun doctorStaysInTheDoctorGraph() = withApp(start = Graph.Doctor) {
        pending.set(PushTarget.MedicalRecord("a"))
        settle()
        assertTrue(navController.currentDestination!!.hasRoute<Screen.DoctorMedicalRecordDetails>())
    }

    @Test
    fun changedRecordIsReportedToTheListOnce() = withApp {
        navController.navigate(Screen.PatientMedicalRecords)
        settle()
        navController.navigate(Screen.PatientMedicalRecordDetails("a"))
        settle()
        navController.setResult(RECORD_CHANGED_RESULT, true)
        navController.popBackStack()
        settle()
        assertEquals(1, reportedChanges)
        navController.navigate(Screen.PatientMedicalRecordDetails("b"))
        settle()
        navController.popBackStack()
        settle()
        assertEquals(1, reportedChanges)
    }
}
