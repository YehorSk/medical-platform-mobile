package com.yehorsk.medical_platform_mobile.testing

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.AnnotatedString
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventDispatcherOwner
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.di.coreDataModule
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.ui.locale.ProvideAppLanguage
import com.yehorsk.medical_platform_mobile.feature.appointments.di.appointmentModule
import com.yehorsk.medical_platform_mobile.feature.auth.di.authModule
import com.yehorsk.medical_platform_mobile.feature.chat.di.chatModule
import com.yehorsk.medical_platform_mobile.feature.connections.di.connectionsModule
import com.yehorsk.medical_platform_mobile.feature.dashboard.di.dashboardModule
import com.yehorsk.medical_platform_mobile.feature.medical.di.medicalRecordModule
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationDao
import com.yehorsk.medical_platform_mobile.feature.notifications.di.notificationsModule
import com.yehorsk.medical_platform_mobile.feature.settings.di.settingsModule
import com.yehorsk.medical_platform_mobile.navigation.Graph
import com.yehorsk.medical_platform_mobile.navigation.doctorNavGraph
import com.yehorsk.medical_platform_mobile.navigation.patientNavGraph
import com.yehorsk.theme.AppTheme
import io.ktor.client.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.koin.compose.KoinIsolatedContext
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import java.util.Locale

fun connectivity(isConnected: Flow<Boolean> = flowOf(true)) = ConnectivityObserver().also { observer ->
    ConnectivityObserver::class.java.getDeclaredField("isConnected")
        .apply { isAccessible = true }
        .set(observer, isConnected)
}

@OptIn(InternalComposeUiApi::class)
class AppScene(start: Graph, width: Int, height: Int, respond: (Request) -> FakeResponse) :
    LifecycleOwner, ViewModelStoreOwner, NavigationEventDispatcherOwner {
    override val lifecycle = LifecycleRegistry(this).apply { currentState = Lifecycle.State.RESUMED }
    override val viewModelStore = ViewModelStore()
    override val navigationEventDispatcher = NavigationEventDispatcher()
    val notificationDao = InMemoryNotificationDao()
    lateinit var navController: NavHostController
    private var time = 0L

    private val koin = koinApplication {
        val session = InMemorySession(authDto("user", "access", "refresh"))
        modules(
            authModule,
            settingsModule,
            chatModule,
            dashboardModule,
            medicalRecordModule,
            coreDataModule,
            connectionsModule,
            appointmentModule,
            notificationsModule,
            module {
                single<DataStore<Preferences>> { InMemoryPreferences() }
                single<NotificationDao> { notificationDao }
                single<SessionStorage> { session }
                single<MainLogger> { SilentLogger }
                single<ConnectivityObserver> { connectivity() }
                single<HttpClient> { fakeClient(session, respond = respond) }
            }
        )
    }

    private val scene = ImageComposeScene(width, height, coroutineContext = Dispatchers.Main).apply {
        setContent {
            CompositionLocalProvider(
                LocalLifecycleOwner provides this@AppScene,
                LocalViewModelStoreOwner provides this@AppScene,
                LocalNavigationEventDispatcherOwner provides this@AppScene
            ) {
                KoinIsolatedContext(koin) {
                    ProvideAppLanguage(AppLanguage.ENGLISH) {
                        AppTheme {
                            navController = rememberNavController()
                            NavHost(navController, startDestination = start) {
                                patientNavGraph(navController = navController)
                                doctorNavGraph(navController = navController)
                            }
                        }
                    }
                }
            }
        }
    }

    suspend fun settle() = repeat(8) {
        time += 200_000_000L
        scene.render(time)
        delay(15)
    }

    suspend fun settleUntil(what: String, condition: () -> Boolean) {
        repeat(60) {
            if (condition()) return
            settle()
        }
        error("Never happened: $what. On screen: ${texts()}")
    }

    private fun nodes() = scene.semanticsOwners.flatMap { it.getAllSemanticsNodes(mergingEnabled = true) }

    private fun SemanticsNode.texts() =
        config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
            listOfNotNull(config.getOrNull(SemanticsProperties.EditableText)?.text) +
            config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()

    fun texts() = nodes().flatMap { it.texts() }

    fun shows(text: String) = texts().any { text in it }

    fun topOf(text: String) = nodes().first { text in it.texts() }.positionInRoot.y

    suspend fun click(text: String) {
        val node = nodes().lastOrNull {
            it.texts().any { shown -> text in shown } && it.config.getOrNull(SemanticsActions.OnClick) != null
        } ?: error("No button \"$text\". On screen: ${texts()}")
        node.config[SemanticsActions.OnClick].action!!.invoke()
        settle()
    }

    suspend fun type(text: String) {
        nodes().first { it.config.getOrNull(SemanticsActions.SetText) != null }
            .config[SemanticsActions.SetText].action!!.invoke(AnnotatedString(text))
        settle()
    }

    suspend fun scrollTo(index: Int) {
        nodes().first { it.config.getOrNull(SemanticsActions.ScrollToIndex) != null }
            .config[SemanticsActions.ScrollToIndex].action!!.invoke(index)
        settle()
    }

    fun close() {
        scene.close()
        viewModelStore.clear()
        koin.close()
    }
}

fun withAppScene(
    start: Graph,
    width: Int = 400,
    height: Int = 800,
    respond: (Request) -> FakeResponse,
    block: suspend AppScene.() -> Unit
) = runBlocking {
    val defaultLocale = Locale.getDefault()
    withContext(Dispatchers.Main) {
        val app = AppScene(start, width, height, respond)
        try {
            app.settle()
            app.block()
        } finally {
            app.close()
            Locale.setDefault(defaultLocale)
        }
    }
}
