package com.yehorsk.medical_platform_mobile.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.NavController
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigationevent.NavigationEventDispatcher
import androidx.navigationevent.NavigationEventHandler
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLockManager
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import kotlinx.coroutines.flow.first
import org.koin.compose.koinInject

@Composable
fun AppLockEffect(
    navController: NavHostController,
    isLoggedIn: Boolean,
    userId: String?,
    userRole: UserRole?,
    appLockManager: AppLockManager = koinInject()
) {
    val currentEntry by navController.currentBackStackEntryAsState()
    val needsUnlock = isLoggedIn && currentEntry?.destination?.isInAuthGraph() == false

    LaunchedEffect(needsUnlock, userId, userRole) {
        if (!needsUnlock || userId == null || userRole == null) return@LaunchedEffect
        appLockManager.isUnlocked.first { !it }
        navController.navigateToLocalAuth(userId = userId, userRole = userRole)
    }
}

@Composable
internal fun BlockBackEffect(isEnabled: Boolean) {
    val dispatcher = checkNotNull(LocalNavigationEventDispatcherOwner.current).navigationEventDispatcher

    DisposableEffect(dispatcher, isEnabled) {
        val handler = object : NavigationEventHandler<NavigationEventInfo>(
            initialInfo = NavigationEventInfo.None,
            isBackEnabled = isEnabled,
            isForwardEnabled = false
        ) {
            override fun onBackCompleted() = Unit
        }
        dispatcher.addHandler(handler, NavigationEventDispatcher.PRIORITY_OVERLAY)
        onDispose { handler.remove() }
    }
}

internal fun NavController.isLockedOverScreen(): Boolean =
    previousBackStackEntry?.destination?.isInAuthGraph() == false

internal fun NavDestination.isInAuthGraph(): Boolean =
    hierarchy.any { it.hasRoute<Graph.Authentication>() }
