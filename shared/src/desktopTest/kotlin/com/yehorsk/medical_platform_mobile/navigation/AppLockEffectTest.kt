package com.yehorsk.medical_platform_mobile.navigation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.ImageComposeScene
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.NavigationEventHandler
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLifecycleObserver
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLockManager
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.navigation.navTypes.serializableType
import com.yehorsk.medical_platform_mobile.testing.InMemorySession
import com.yehorsk.medical_platform_mobile.testing.authDto
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlin.reflect.typeOf
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AppLockEffectTest {

    private val scope = CoroutineScope(Job() + Dispatchers.Default)

    @AfterTest
    fun tearDown() = scope.cancel()

    private class FormViewModel : ViewModel() {
        var text = ""
    }

    private class AppProcess(scope: CoroutineScope, restoredState: Map<String, List<Any?>>?) :
        LifecycleOwner, ViewModelStoreOwner, NavigationEventDispatcherOwner {
        private val session = InMemorySession(authDto("user", "access", "refresh"))
        val lockManager = AppLockManager(AppLifecycleObserver(), session, scope)
        override val navigationEventDispatcher = NavigationEventDispatcher()
        private val backInput = DirectNavigationEventInput().also { navigationEventDispatcher.addInput(it) }
        lateinit var form: FormViewModel
        lateinit var savedText: MutableState<String>
        val savedState = SaveableStateRegistry(restoredState) { true }
        override val lifecycle = LifecycleRegistry(this).apply { currentState = Lifecycle.State.RESUMED }
        override val viewModelStore = ViewModelStore()
        lateinit var navController: NavHostController
        private var time = 0L

        val scene = ImageComposeScene(400, 800, coroutineContext = Dispatchers.Main).apply {
            setContent {
                CompositionLocalProvider(
                    LocalLifecycleOwner provides this@AppProcess,
                    LocalViewModelStoreOwner provides this@AppProcess,
                    LocalNavigationEventDispatcherOwner provides this@AppProcess,
                    LocalSaveableStateRegistry provides savedState
                ) {
                    navController = rememberNavController()
                    NavHost(navController, startDestination = Graph.Authentication as Graph) {
                        navigation<Graph.Authentication>(startDestination = Screen.Login) {
                            composable<Screen.Login> { }
                            composable<Screen.LocalAuth>(
                                typeMap = mapOf(typeOf<UserRole>() to serializableType<UserRole>())
                            ) {
                                BlockBackEffect(isEnabled = remember { navController.isLockedOverScreen() })
                            }
                        }
                        navigation<Graph.Patient>(startDestination = Screen.Home) {
                            composable<Screen.Home> { }
                            composable<Screen.PatientMedicalRecords> {
                                form = viewModel { FormViewModel() }
                                savedText = rememberSaveable { mutableStateOf("") }
                            }
                        }
                    }
                    AppLockEffect(
                        navController = navController,
                        isLoggedIn = true,
                        userId = "user",
                        userRole = UserRole.PATIENT,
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

        suspend fun openForm() {
            settle()
            lockManager.markUnlocked()
            navController.openAfterUnlock(UserRole.PATIENT)
            navController.navigate(Screen.PatientMedicalRecords)
            settle()
        }

        suspend fun lock() {
            session.clearAuthData()
            settle()
            session.setAuthData(authDto("user", "access", "refresh"))
            settle()
        }

        suspend fun unlock() {
            lockManager.markUnlocked()
            navController.openAfterUnlock(UserRole.PATIENT)
            settle()
        }

        suspend fun pressBack() {
            backInput.backCompleted()
            settle()
        }

        suspend fun swipeBack(isCancelled: Boolean) {
            backInput.backStarted(NavigationEvent())
            backInput.backProgressed(NavigationEvent(progress = 0.5f))
            settle()
            if (isCancelled) backInput.backCancelled() else backInput.backCompleted()
            settle()
        }
    }

    private fun withApp(block: suspend AppProcess.() -> Unit) = runBlocking {
        withContext(Dispatchers.Main) {
            val app = AppProcess(scope, restoredState = null)
            app.block()
            app.scene.close()
        }
    }

    @Test
    fun unlockingReturnsToTheSameScreenWithItsText() = withApp {
        openForm()
        val formBefore = form
        form.text = "typed in the view model"
        savedText.value = "typed on the screen"

        lock()
        assertTrue(navController.currentDestination!!.hasRoute<Screen.LocalAuth>())
        unlock()

        assertTrue(navController.currentDestination!!.hasRoute<Screen.PatientMedicalRecords>())
        assertTrue(formBefore === form)
        assertEquals("typed in the view model", form.text)
        assertEquals("typed on the screen", savedText.value)
        pressBack()
        assertTrue(navController.currentDestination!!.hasRoute<Screen.Home>())
    }

    @Test
    fun backDoesNotSkipThePin() = withApp {
        openForm()
        lock()
        var backsBehindThePin = 0
        navigationEventDispatcher.addHandler(
            object : NavigationEventHandler<NavigationEventInfo>(
                initialInfo = NavigationEventInfo.None,
                isBackEnabled = true,
                isForwardEnabled = false
            ) {
                override fun onBackCompleted() {
                    backsBehindThePin++
                }
            }
        )
        pressBack()
        swipeBack(isCancelled = true)
        swipeBack(isCancelled = false)
        assertTrue(navController.currentDestination!!.hasRoute<Screen.LocalAuth>())
        assertEquals(0, backsBehindThePin)

        unlock()
        pressBack()
        assertEquals(1, backsBehindThePin)
    }

    @Test
    fun screenLocksAgainAfterItWasUnlocked() = withApp {
        openForm()
        repeat(2) {
            lock()
            assertTrue(navController.currentDestination!!.hasRoute<Screen.LocalAuth>())
            unlock()
            assertTrue(navController.currentDestination!!.hasRoute<Screen.PatientMedicalRecords>())
        }
    }

    @Test
    fun signingInOpensHomeWithNothingBehindIt() = withApp {
        settle()
        navController.navigateToLocalAuth(userId = "user", userRole = UserRole.PATIENT)
        settle()
        assertEquals(false, navController.isLockedOverScreen())
        unlock()
        assertTrue(navController.currentDestination!!.hasRoute<Screen.Home>())
        assertNull(navController.previousBackStackEntry)
    }

    @Test
    fun restoredScreenAsksForThePinAndStaysOpenOnceUnlocked() = runBlocking {
        withContext(Dispatchers.Main) {
            val first = AppProcess(scope, restoredState = null)
            first.settle()
            first.lockManager.markUnlocked()
            first.navController.navigate(Graph.Patient) { popUpTo(0) { inclusive = true } }
            first.navController.navigate(Screen.PatientMedicalRecords)
            first.settle()
            assertTrue(first.navController.currentDestination!!.hasRoute<Screen.PatientMedicalRecords>())
            val saved = first.savedState.performSave()
            first.scene.close()

            val restarted = AppProcess(scope, restoredState = saved)
            restarted.settle()
            assertTrue(restarted.navController.currentDestination!!.hasRoute<Screen.LocalAuth>())
            restarted.unlock()
            assertTrue(restarted.navController.currentDestination!!.hasRoute<Screen.PatientMedicalRecords>())
            restarted.scene.close()
        }
    }
}
