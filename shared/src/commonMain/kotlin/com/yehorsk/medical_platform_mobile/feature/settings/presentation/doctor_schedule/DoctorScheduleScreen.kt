package com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.rememberDiscardChangesGuard
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.component.SettingsMainHeader
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.component.WeeklyScheduleList
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel.DoctorScheduleAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel.DoctorScheduleUiState
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel.DoctorScheduleViewModel
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.schedule_save_btn
import medicalplatformmobile.shared.generated.resources.try_again
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DoctorScheduleScreen(
    modifier: Modifier = Modifier,
    viewModel: DoctorScheduleViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit
){
    val state by viewModel.state.collectAsStateWithLifecycle()
    val leave = rememberDiscardChangesGuard(
        hasUnsavedChanges = state.hasUnsavedChanges,
        isSaving = state.isSaving,
        onLeave = onGoBackClicked
    )
    DoctorScheduleScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when(action){
                DoctorScheduleAction.OnGoBackClicked -> leave()
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun DoctorScheduleScreenRoot(
    modifier: Modifier = Modifier,
    state: DoctorScheduleUiState,
    onAction: (DoctorScheduleAction) -> Unit
){
    val loadError = state.loadError

    Column(modifier = modifier.fillMaxSize()) {
        SettingsMainHeader(
            showGoBackButton = true,
            showUserData = false,
            onGoBackButtonClicked = {
                onAction(DoctorScheduleAction.OnGoBackClicked)
            }
        )
        when {
            state.isLoading -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            loadError != null -> {
                DefaultEmptyState(
                    text = loadError.asString(),
                    modifier = Modifier.weight(1f)
                )
                DefaultButton(
                    modifier = Modifier.padding(12.dp),
                    text = stringResource(UiRes.string.try_again),
                    onClick = { onAction(DoctorScheduleAction.OnRetryClicked) }
                )
            }
            else -> {
                WeeklyScheduleList(
                    schedule = state.schedule,
                    expandedDay = state.expandedDay,
                    modifier = Modifier.weight(1f),
                    onDayClick = { onAction(DoctorScheduleAction.DayClicked(it)) },
                    onDayChange = { onAction(DoctorScheduleAction.DayChanged(it)) },
                    onCopyToDays = { source, targets ->
                        onAction(DoctorScheduleAction.CopyToDays(source, targets))
                    },
                )
                DefaultButton(
                    modifier = Modifier.padding(12.dp),
                    text = stringResource(UiRes.string.schedule_save_btn),
                    loading = state.isSaving,
                    enabled = state.canSave,
                    onClick = { onAction(DoctorScheduleAction.OnSaveClicked) }
                )
            }
        }
    }
}
