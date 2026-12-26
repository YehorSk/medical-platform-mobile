package com.yehorsk.medical_platform_mobile.navigation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.saveable.SaveableStateRegistry
import androidx.compose.ui.ImageComposeScene
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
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
import kotlin.test.assertTrue

class AppLockEffectTest {

    private val scope = CoroutineScope(Job() + Dispatchers.Default)

    @AfterTest
    fun tearDown() = scope.cancel()

    private class AppProcess(scope: CoroutineScope, restoredState: Map<String, List<Any?>>?) :
        LifecycleOwner, ViewModelStoreOwner {
        val lockManager = AppLockManager(
            AppLifecycleObserver(),
            InMemorySession(authDto("user", "access", "refresh")),
            scope
        )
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
                    LocalSaveableStateRegistry provides savedState
                ) {
                    navController = rememberNavController()
                    NavHost(navController, startDestination = Graph.Authentication as Graph) {
                        navigation<Graph.Authentication>(startDestination = Screen.Login) {
                            composable<Screen.Login> { }
                            composable<Screen.LocalAuth>(
                                typeMap = mapOf(typeOf<UserRole>() to serializableType<UserRole>())
                            ) { }
                        }
                        navigation<Graph.Patient>(startDestination = Screen.Home) {
                            composable<Screen.Home> { }
                            composable<Screen.PatientMedicalRecords> { }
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
            restarted.scene.close()
        }
    }
}
