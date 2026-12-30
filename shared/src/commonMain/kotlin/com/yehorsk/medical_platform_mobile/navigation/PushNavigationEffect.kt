package com.yehorsk.medical_platform_mobile.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.toRoute
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLockManager
import com.yehorsk.medical_platform_mobile.core.data.push.PendingPushNavigation
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.domain.push.PushTarget
import org.koin.compose.koinInject

/**
 * Opens the screen for a tapped notification once the user is inside their own
 * (patient or doctor) graph, i.e. after login and the PIN screen. The graph comes from
 * the session, never from the push payload. Without a session the target is dropped.
 */
@Composable
fun PushNavigationEffect(
    navController: NavHostController,
    isCheckingAuth: Boolean,
    isLoggedIn: Boolean,
    pendingPushNavigation: PendingPushNavigation = koinInject(),
    appLockManager: AppLockManager = koinInject()
) {
    val target by pendingPushNavigation.target.collectAsStateWithLifecycle()
    val currentEntry by navController.currentBackStackEntryAsState()
    val graphRole = currentEntry?.destination?.hierarchy?.firstNotNullOfOrNull {
        when {
            it.hasRoute(Graph.Patient::class) -> UserRole.PATIENT
            it.hasRoute(Graph.Doctor::class) -> UserRole.DOCTOR
            else -> null
        }
    }

    LaunchedEffect(target, graphRole, isCheckingAuth, isLoggedIn) {
        val pending = target ?: return@LaunchedEffect
        when {
            !isCheckingAuth && !isLoggedIn -> pendingPushNavigation.consume()
            graphRole != null && appLockManager.isUnlocked.value -> {
                pendingPushNavigation.consume()
                val opensAnotherItem = when (pending) {
                    is PushTarget.MedicalRecord -> currentEntry?.openRecordId() != pending.recordId
                    is PushTarget.Appointment -> currentEntry?.openAppointmentId() != pending.appointmentId
                    else -> false
                }
                navController.navigate(pending.toScreen(graphRole)) {
                    launchSingleTop = !opensAnotherItem
                }
            }
        }
    }
}

private fun NavBackStackEntry.openRecordId(): String? = when {
    destination.hasRoute<Screen.PatientMedicalRecordDetails>() ->
        toRoute<Screen.PatientMedicalRecordDetails>().recordId
    destination.hasRoute<Screen.DoctorMedicalRecordDetails>() ->
        toRoute<Screen.DoctorMedicalRecordDetails>().recordId
    else -> null
}

private fun NavBackStackEntry.openAppointmentId(): String? =
    if (destination.hasRoute<Screen.AppointmentDetails>()) toRoute<Screen.AppointmentDetails>().appointmentId
    else null

internal fun PushTarget.toScreen(role: UserRole): Screen = when (this) {
    is PushTarget.Chat -> Screen.ChatDetails(conversationId)
    is PushTarget.Appointment -> Screen.AppointmentDetails(appointmentId)
    PushTarget.MedicalRecords -> Screen.Health
    is PushTarget.MedicalRecord -> when (role) {
        UserRole.PATIENT -> Screen.PatientMedicalRecordDetails(recordId)
        UserRole.DOCTOR -> Screen.DoctorMedicalRecordDetails(recordId)
    }
    is PushTarget.Devices -> Screen.Devices(newSessionId)
}
