package com.yehorsk.medical_platform_mobile.navigation

import androidx.compose.runtime.CompositionLocalProvider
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
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.navigation.navTypes.serializableType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlin.reflect.typeOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SignOutNavigationTest {

    private class ChatViewModel(private val onCleared: () -> Unit) : ViewModel() {
        override fun onCleared() = onCleared.invoke()
    }

    private class TestApp : LifecycleOwner, ViewModelStoreOwner {
        override val lifecycle = LifecycleRegistry(this).apply { currentState = Lifecycle.State.RESUMED }
        override val viewModelStore = ViewModelStore()
        lateinit var navController: NavHostController
        var openChats = 0
        private var time = 0L

        val scene = ImageComposeScene(400, 800, coroutineContext = Dispatchers.Main).apply {
            setContent {
                CompositionLocalProvider(
                    LocalLifecycleOwner provides this@TestApp,
                    LocalViewModelStoreOwner provides this@TestApp
                ) {
                    navController = rememberNavController()
                    NavHost(navController, startDestination = Graph.Authentication as Graph) {
                        navigation<Graph.Authentication>(startDestination = Screen.Login) {
                            composable<Screen.Login> { }
                            composable<Screen.LocalAuth>(
                                typeMap = mapOf(typeOf<UserRole>() to serializableType<UserRole>())
                            ) { }
                        }
                        navigation<Graph.Doctor>(startDestination = Screen.Home) {
                            composable<Screen.Home> { }
                            composable<Screen.Chat> { }
                            composable<Screen.ChatDetails> { }
                        }
                        navigation<Graph.Patient>(startDestination = Screen.Home) {
                            composable<Screen.Home> { }
                            composable<Screen.Chat> { }
                            composable<Screen.ChatDetails> {
                                viewModel {
                                    openChats++
                                    ChatViewModel { openChats-- }
                                }
                            }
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

        suspend fun signIn(graph: Graph) {
            navController.navigate(graph) { popUpTo(Graph.Authentication) { inclusive = true } }
            settle()
        }
    }

    @Test
    fun nextPatientDoesNotGetThePreviousUsersTabs() = nextUserStartsClean(Graph.Patient)

    @Test
    fun nextDoctorDoesNotGetThePreviousPatientsTabs() = nextUserStartsClean(Graph.Doctor)

    @Test
    fun signingOutOnThePinScreenAlsoClearsTabs() = nextUserStartsClean(Graph.Patient) {
        navigateToLocalAuth(userId = "user", userRole = UserRole.PATIENT)
    }

    private fun nextUserStartsClean(
        nextUser: Graph,
        beforeSignOut: NavHostController.() -> Unit = {}
    ) = runBlocking {
        withContext(Dispatchers.Main) {
            val app = TestApp()
            app.settle()
            app.signIn(Graph.Patient)
            app.navController.navigateToTab(Screen.Chat)
            app.settle()
            app.navController.navigate(Screen.ChatDetails("previous-user-chat"))
            app.settle()
            app.navController.navigateToTab(Screen.Home)
            app.settle()
            assertEquals(1, app.openChats)

            app.navController.beforeSignOut()
            app.settle()
            app.navController.navigateToLogin()
            app.settle()
            assertTrue(app.navController.currentDestination!!.hasRoute<Screen.Login>())
            assertEquals(0, app.openChats)

            app.signIn(nextUser)
            app.navController.navigateToTab(Screen.Chat)
            app.settle()
            assertTrue(app.navController.currentDestination!!.hasRoute<Screen.Chat>())
            app.scene.close()
        }
    }
}
