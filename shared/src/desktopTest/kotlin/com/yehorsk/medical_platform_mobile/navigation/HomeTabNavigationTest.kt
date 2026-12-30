package com.yehorsk.medical_platform_mobile.navigation

import androidx.compose.runtime.CompositionLocalProvider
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertTrue

class HomeTabNavigationTest {

    private class TestApp : LifecycleOwner, ViewModelStoreOwner {
        override val lifecycle = LifecycleRegistry(this).apply { currentState = Lifecycle.State.RESUMED }
        override val viewModelStore = ViewModelStore()
        lateinit var navController: NavHostController
        private var time = 0L

        val scene = ImageComposeScene(400, 800, coroutineContext = Dispatchers.Main).apply {
            setContent {
                CompositionLocalProvider(
                    LocalLifecycleOwner provides this@TestApp,
                    LocalViewModelStoreOwner provides this@TestApp
                ) {
                    navController = rememberNavController()
                    NavHost(navController, startDestination = Graph.Patient as Graph) {
                        navigation<Graph.Patient>(startDestination = Screen.Home) {
                            composable<Screen.Home> { }
                            composable<Screen.Chat> { }
                            composable<Screen.ChatDetails> { }
                            composable<Screen.Connect> { }
                            composable<Screen.Health> { }
                            composable<Screen.Notifications> { }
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

        suspend fun open(screen: Screen) {
            navController.navigate(screen)
            settle()
        }

        suspend fun openTab(screen: Screen, keepState: Boolean = true) {
            navController.navigateToTab(screen, keepState)
            settle()
        }

        inline fun <reified T : Screen> assertOpen() =
            assertTrue(navController.currentDestination!!.hasRoute<T>())
    }

    private fun withApp(block: suspend TestApp.() -> Unit) = runBlocking {
        withContext(Dispatchers.Main) {
            val app = TestApp()
            app.settle()
            app.block()
            app.scene.close()
        }
    }

    @Test
    fun homeOpensAfterLeavingNotificationsThroughAnotherTab() = withApp {
        open(Screen.Notifications)
        openTab(Screen.Chat, keepState = false)
        assertOpen<Screen.Chat>()

        openTab(Screen.Home)
        assertOpen<Screen.Home>()

        openTab(Screen.Connect)
        openTab(Screen.Home)
        assertOpen<Screen.Home>()
    }

    @Test
    fun homeOpensAfterHealthWasOpenedFromANotification() = withApp {
        open(Screen.Health)

        openTab(Screen.Home)
        assertOpen<Screen.Home>()
    }

    @Test
    fun otherTabsStillReopenWhereTheyWereLeft() = withApp {
        openTab(Screen.Chat)
        open(Screen.ChatDetails("chat"))
        openTab(Screen.Home)
        assertOpen<Screen.Home>()

        openTab(Screen.Chat)
        assertOpen<Screen.ChatDetails>()
    }
}
