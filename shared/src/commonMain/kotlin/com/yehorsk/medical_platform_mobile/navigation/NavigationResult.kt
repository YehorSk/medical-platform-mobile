package com.yehorsk.medical_platform_mobile.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController

internal const val RECORD_CHANGED_RESULT = "recordChanged"
internal const val APPOINTMENT_CHANGED_RESULT = "appointmentChanged"
internal const val DELETED_EXPORT_RESULT = "deletedExportId"

internal fun NavController.setResult(key: String, value: Any) {
    previousBackStackEntry?.savedStateHandle?.set(key, value)
}

@Composable
internal fun <T : Any> NavigationResultEffect(
    backStackEntry: NavBackStackEntry,
    key: String,
    onResult: (T) -> Unit
) {
    val handle = backStackEntry.savedStateHandle
    val result by handle.getStateFlow<T?>(key, null).collectAsStateWithLifecycle()
    LaunchedEffect(result) {
        result?.let {
            handle[key] = null
            onResult(it)
        }
    }
}
