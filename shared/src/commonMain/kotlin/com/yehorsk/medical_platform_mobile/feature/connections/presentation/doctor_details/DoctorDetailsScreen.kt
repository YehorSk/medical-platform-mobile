package com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.domain.model.AccessStatus
import com.yehorsk.medical_platform_mobile.core.domain.model.Doctor
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultInfoCard
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.DestructiveConfirmationDialog
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.component.DataAccessCard
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.component.DoctorHeaderCard
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.component.WeeklyScheduleCard
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.component.WorkplaceCard
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.viewmodel.DoctorDetailsAction
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.viewmodel.DoctorDetailsState
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.doctor_details.viewmodel.DoctorDetailsViewModel
import com.yehorsk.medical_platform_mobile.util.specializationDisplayName
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.about
import medicalplatformmobile.shared.generated.resources.cancel_btn
import medicalplatformmobile.shared.generated.resources.doctor
import medicalplatformmobile.shared.generated.resources.grant_access
import medicalplatformmobile.shared.generated.resources.grant_access_btn
import medicalplatformmobile.shared.generated.resources.grant_access_descr
import medicalplatformmobile.shared.generated.resources.person_24px
import medicalplatformmobile.shared.generated.resources.revoke_access
import medicalplatformmobile.shared.generated.resources.revoke_access_btn
import medicalplatformmobile.shared.generated.resources.revoke_access_descr
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun DoctorDetailsScreen(
    modifier: Modifier = Modifier,
    viewModel: DoctorDetailsViewModel,
    goBack: () -> Unit,
    onBookAppointmentClicked: (Doctor) -> Unit,
    onOpenChatClicked: (String) -> Unit
){
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DoctorDetailsScreenRoot(
        modifier = modifier,
        state = state,
       onAction = { action ->
           when(action){
               is DoctorDetailsAction.GoBackClicked -> {
                   goBack()
               }
               is DoctorDetailsAction.OnBookAppointmentClicked -> {
                   state.doctorDetails?.let {
                       onBookAppointmentClicked(it)
                   }
               }
               is DoctorDetailsAction.OnOpenChatClicked -> {
                   state.conversationId?.let {
                       onOpenChatClicked(it)
                   }
               }
               else -> {
                   viewModel.onAction(action)
               }
           }
       }
    )
}

@Composable
fun DoctorDetailsScreenRoot(
    modifier: Modifier = Modifier,
    state: DoctorDetailsState,
    onAction: (DoctorDetailsAction) -> Unit
){
    val large = currentWindowLayout().isExpanded

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.doctor),
            showGoBackButton = true,
            onGoBackClicked = { onAction(DoctorDetailsAction.GoBackClicked) }
        )
        Box(modifier = Modifier.fillMaxSize()) {
            state.doctorDetails?.let { doctor ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    DoctorDetailsContent(
                        modifier = Modifier
                            .widthIn(max = 1000.dp)
                            .fillMaxWidth()
                            .padding(if (large) 24.dp else 16.dp),
                        state = state,
                        doctor = doctor,
                        large = large,
                        onAction = onAction
                    )
                }
            }
            if (state.isLoadingDoctor) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
    if(state.showGrantConfirmation) {
        DestructiveConfirmationDialog(
            title = stringResource(UiRes.string.grant_access),
            description = stringResource(UiRes.string.grant_access_descr),
            confirmButtonText = stringResource(UiRes.string.grant_access_btn),
            cancelButtonText = stringResource(UiRes.string.cancel_btn),
            onDismiss = {
                onAction(DoctorDetailsAction.HideConfirmationDialog)
            },
            onCancelClick = {
                onAction(DoctorDetailsAction.HideConfirmationDialog)
            },
            onConfirmClick = {
                onAction(DoctorDetailsAction.OnGrantAccessClicked)
            },
        )
    }
    if(state.showRevokeConfirmation) {
        DestructiveConfirmationDialog(
            title = stringResource(UiRes.string.revoke_access),
            description = stringResource(UiRes.string.revoke_access_descr),
            confirmButtonText = stringResource(UiRes.string.revoke_access_btn),
            cancelButtonText = stringResource(UiRes.string.cancel_btn),
            onDismiss = {
                onAction(DoctorDetailsAction.HideRevokeConfirmationDialog)
            },
            onCancelClick = {
                onAction(DoctorDetailsAction.HideRevokeConfirmationDialog)
            },
            onConfirmClick = {
                onAction(DoctorDetailsAction.OnRevokeAccessClicked)
            },
        )
    }
}

@Composable
private fun DoctorDetailsContent(
    modifier: Modifier = Modifier,
    state: DoctorDetailsState,
    doctor: Doctor,
    large: Boolean,
    onAction: (DoctorDetailsAction) -> Unit
) {
    if (large) {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                DoctorInfoCards(state = state, doctor = doctor, onAction = onAction)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                ScheduleAndAccessCards(state = state, doctor = doctor, onAction = onAction)
            }
        }
    } else {
        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            DoctorInfoCards(state = state, doctor = doctor, onAction = onAction)
            ScheduleAndAccessCards(state = state, doctor = doctor, onAction = onAction)
        }
    }
}

@Composable
private fun DoctorInfoCards(
    state: DoctorDetailsState,
    doctor: Doctor,
    onAction: (DoctorDetailsAction) -> Unit
) {
    DoctorHeaderCard(
        title = doctor.user?.title ?: "",
        firstName = doctor.user?.firstName ?: "",
        lastName = doctor.user?.lastName ?: "",
        specialization = doctor.specialization?.let { specializationDisplayName(it.name).asString() },
        showChat = state.patientAccess?.status == AccessStatus.APPROVED && state.conversationId != null,
        chatEnabled = state.isConnected,
        onBookClicked = { onAction(DoctorDetailsAction.OnBookAppointmentClicked) },
        onChatClicked = { onAction(DoctorDetailsAction.OnOpenChatClicked) }
    )
    if (doctor.description.isNotBlank()) {
        DefaultInfoCard(
            iconRes = painterResource(UiRes.drawable.person_24px),
            title = stringResource(UiRes.string.about),
            content = doctor.description
        )
    }
    doctor.workplace?.let { WorkplaceCard(workplace = it) }
}

@Composable
private fun ScheduleAndAccessCards(
    state: DoctorDetailsState,
    doctor: Doctor,
    onAction: (DoctorDetailsAction) -> Unit
) {
    WeeklyScheduleCard(daySchedule = doctor.daySchedules)
    DataAccessCard(
        hasAccess = state.patientAccess?.status == AccessStatus.APPROVED,
        enabled = state.isConnected && !state.isLoadingDoctor,
        onGrantClicked = { onAction(DoctorDetailsAction.ShowConfirmationDialog) },
        onRevokeClicked = { onAction(DoctorDetailsAction.ShowRevokeConfirmationDialog) }
    )
}
