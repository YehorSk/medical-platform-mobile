package com.yehorsk.medical_platform_mobile

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.yehorsk.medical_platform_mobile.navigation.Screen
import com.yehorsk.medical_platform_mobile.navigation.isInAuthGraph
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.*
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.yehorsk.medical_platform_mobile.core.util.AuthEvent
import com.yehorsk.medical_platform_mobile.core.util.AuthEventManager
import com.yehorsk.medical_platform_mobile.core.util.LocalSnackbarHostState
import com.yehorsk.medical_platform_mobile.core.util.ObserveAsEvents
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import com.yehorsk.medical_platform_mobile.core.ui.SplashScreen
import com.yehorsk.medical_platform_mobile.core.ui.permissions.NotificationPermissionEffect
import com.yehorsk.medical_platform_mobile.core.ui.locale.ProvideAppLanguage
import com.yehorsk.medical_platform_mobile.navigation.AppLockEffect
import com.yehorsk.medical_platform_mobile.navigation.NavigationRoot
import com.yehorsk.medical_platform_mobile.navigation.PushNavigationEffect
import com.yehorsk.medical_platform_mobile.navigation.navigateToLogin
import com.yehorsk.theme.AppTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
@Preview
fun App(
    viewModel: MainViewModel = koinViewModel(),
    authEventManager: AuthEventManager = koinInject(),
    onReady: () -> Unit = {}
) {

    val navController = rememberNavController()
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    ObserveAsEvents(authEventManager.authEvents){event ->
        when(event) {
            is AuthEvent.SignedOut -> scope.launch {
                navController.currentBackStackEntryFlow.first()
                navController.navigateToLogin()
                event.message?.let { message ->
                    SnackbarController.sendEvent(SnackbarEvent(message = message.asStringAsync()))
                }
            }
            AuthEvent.TermsRequired -> if (navController.currentDestination?.isInAuthGraph() == false) {
                navController.navigate(Screen.Terms(canAccept = true)) { launchSingleTop = true }
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.checkSession()
    }

    ObserveAsEvents(flow = SnackbarController.events, snackbarHostState) { event ->
        scope.launch{
            snackbarHostState.currentSnackbarData?.dismiss()

            val result = snackbarHostState.showSnackbar(
                message = if(event.error != null) event.error.toUiText().asStringAsync() else event.message!!,
                actionLabel = event.action?.name,
                duration = SnackbarDuration.Short,
                withDismissAction = true
            )
            if(result == SnackbarResult.ActionPerformed){
                event.action?.action?.invoke()
            }
        }
    }

    val language = state.language
    if (language == null || state.isCheckingAuth) {
        SplashScreen()
        return
    }

    LaunchedEffect(Unit) {
        onReady()
    }

    ProvideAppLanguage(language = language) {
        AppTheme {
            CompositionLocalProvider(
                LocalSnackbarHostState provides snackbarHostState
            ) {
                NavigationRoot(
                    navController = navController,
                    isAuthenticated = state.isLoggedIn,
                    userId = state.userId,
                    userRole = state.userRole,
                    unreadMessageCount = state.unreadMessageCount
                )
                AppLockEffect(
                    navController = navController,
                    isLoggedIn = state.isLoggedIn,
                    userId = state.userId,
                    userRole = state.userRole
                )
                PushNavigationEffect(
                    navController = navController,
                    isCheckingAuth = state.isCheckingAuth,
                    isLoggedIn = state.isLoggedIn
                )
                NotificationPermissionEffect(
                    isLoggedIn = state.isLoggedIn
                )
            }
        }
    }
}