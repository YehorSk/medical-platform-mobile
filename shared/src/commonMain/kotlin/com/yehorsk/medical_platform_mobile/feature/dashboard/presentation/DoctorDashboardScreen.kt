package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components.AppointmentsBlock
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components.RecentConversationsBlock
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components.TermsBanner
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components.TermsRequiredDialog
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel.DashboardAction
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.domain.model.User
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.ui.AppState
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.DashboardTopBar
import com.yehorsk.medical_platform_mobile.core.util.WindowLayout
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel.DashboardState
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel.DashboardViewModel
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.appointment_requests
import medicalplatformmobile.shared.generated.resources.no_appointments_today
import medicalplatformmobile.shared.generated.resources.today
import medicalplatformmobile.shared.generated.resources.upcoming_appointments
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock


@Composable
fun DoctorDashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = koinViewModel(),
    navigateToChatScreen: () -> Unit = {},
    navigateToConversation: (String) -> Unit = {},
    navigateToNotifications: () -> Unit = {},
    navigateToAppointmentsScreen: () -> Unit = {},
    navigateToAppointmentDetails: (String) -> Unit = {},
    navigateToTerms: () -> Unit = {}
){

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onResume(UserRole.DOCTOR)
    }

    DoctorDashboardScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                DashboardAction.OnNavigateToChatScreen -> navigateToChatScreen()
                is DashboardAction.OnConversationClick -> navigateToConversation(action.conversationId)
                DashboardAction.OnNavigateToNotifications -> navigateToNotifications()
                DashboardAction.OnNavigateToAppointmentsScreen -> navigateToAppointmentsScreen()
                is DashboardAction.OnAppointmentClick -> navigateToAppointmentDetails(action.appointmentId)
                DashboardAction.OnNavigateToDoctorsScreen,
                DashboardAction.OnNavigateToMedicalRecords,
                is DashboardAction.OnMedicalRecordClick -> Unit
                DashboardAction.OnReadTermsClicked -> navigateToTerms()
                DashboardAction.OnAcceptTerms,
                DashboardAction.OnReviewTermsClicked,
                DashboardAction.OnDismissTermsDialog -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun DoctorDashboardScreenRoot(
    modifier: Modifier = Modifier,
    state: DashboardState,
    onAction: (DashboardAction) -> Unit = {},
    windowLayout: WindowLayout = currentWindowLayout()
){
    if (state.showTermsDialog) {
        TermsRequiredDialog(
            isAccepting = state.isAcceptingTerms,
            onAcceptClick = { onAction(DashboardAction.OnAcceptTerms) },
            onReadTermsClick = { onAction(DashboardAction.OnReadTermsClicked) },
            onDismiss = { onAction(DashboardAction.OnDismissTermsDialog) }
        )
    }
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {
            DashboardTopBar(
                state = AppState(
                    user = state.user,
                    notificationCount = state.unreadNotificationCount
                ),
                navigateToNotifications = { onAction(DashboardAction.OnNavigateToNotifications) }
            )
            if (windowLayout.isExpanded) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    DoctorAppointments(
                        modifier = Modifier.weight(1f),
                        state = state,
                        onAction = onAction
                    )
                    DoctorConversations(
                        modifier = Modifier.weight(1f),
                        state = state,
                        onAction = onAction
                    )
                }
            } else {
                Column(modifier = Modifier.padding(12.dp)) {
                    DoctorAppointments(
                        state = state,
                        onAction = onAction
                    )
                    DoctorConversations(
                        state = state,
                        onAction = onAction
                    )
                }
            }
        }
        TermsBanner(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            visible = state.needsTermsAcceptance && !state.showTermsDialog,
            onReviewClick = { onAction(DashboardAction.OnReviewTermsClicked) }
        )
    }
}

@Composable
private fun DoctorAppointments(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        if (state.appointmentRequests.isNotEmpty()) {
            AppointmentsBlock(
                title = stringResource(UiRes.string.appointment_requests, state.appointmentRequestsCount),
                appointments = state.appointmentRequests,
                isLoading = state.isLoadingAppointments,
                error = state.appointmentsError,
                role = UserRole.DOCTOR,
                onSeeAllClick = { onAction(DashboardAction.OnNavigateToAppointmentsScreen) },
                onAppointmentClick = { id -> onAction(DashboardAction.OnAppointmentClick(id)) }
            )
        }
        AppointmentsBlock(
            title = stringResource(UiRes.string.today),
            appointments = state.todayAppointments,
            isLoading = state.isLoadingAppointments,
            error = state.appointmentsError,
            role = UserRole.DOCTOR,
            emptyText = stringResource(UiRes.string.no_appointments_today),
            showDate = false,
            onSeeAllClick = { onAction(DashboardAction.OnNavigateToAppointmentsScreen) },
            onAppointmentClick = { id -> onAction(DashboardAction.OnAppointmentClick(id)) }
        )
        AppointmentsBlock(
            title = stringResource(UiRes.string.upcoming_appointments),
            appointments = state.upcomingAppointments,
            isLoading = state.isLoadingAppointments,
            error = state.appointmentsError,
            role = UserRole.DOCTOR,
            onSeeAllClick = { onAction(DashboardAction.OnNavigateToAppointmentsScreen) },
            onAppointmentClick = { id -> onAction(DashboardAction.OnAppointmentClick(id)) }
        )
    }
}

@Composable
private fun DoctorConversations(
    state: DashboardState,
    onAction: (DashboardAction) -> Unit,
    modifier: Modifier = Modifier
) {
    RecentConversationsBlock(
        modifier = modifier,
        state = state,
        onSeeAllClick = { onAction(DashboardAction.OnNavigateToChatScreen) },
        onConversationClick = { id -> onAction(DashboardAction.OnConversationClick(id)) }
    )
}

@Preview
@Composable
fun DoctorDashboardScreenPreview(){
    AppTheme {
        DoctorDashboardScreenRoot(
            state = DashboardState(
                user = User(
                    id = "0",
                    email = "test@gmail.com",
                    firstName = "John",
                    lastName = "Doe",
                    role = "Patient",
                    title = "Bc.",
                    createdAt = Clock.System.now(),
                )
            )
        )
    }
}