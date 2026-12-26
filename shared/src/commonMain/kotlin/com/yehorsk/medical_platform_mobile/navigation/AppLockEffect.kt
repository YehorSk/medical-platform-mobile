package com.yehorsk.medical_platform_mobile.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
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

internal fun NavDestination.isInAuthGraph(): Boolean =
    hierarchy.any { it.hasRoute<Graph.Authentication>() }
