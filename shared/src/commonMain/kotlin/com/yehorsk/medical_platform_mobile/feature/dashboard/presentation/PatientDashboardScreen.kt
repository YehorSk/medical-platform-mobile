package com.yehorsk.medical_platform_mobile.feature.dashboard.presentation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.domain.model.User
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.ui.AppState
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.DashboardTopBar
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components.AppointmentsBlock
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components.FindDoctorsButton
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components.MedicalRecordsBlock
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components.RecentConversationsBlock
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components.TermsBanner
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.components.TermsRequiredDialog
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel.DashboardAction
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel.DashboardState
import com.yehorsk.medical_platform_mobile.feature.dashboard.presentation.viewmodel.DashboardViewModel
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.upcoming_appointments
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Clock

@Composable
fun PatientDashboardScreen(
    modifier: Modifier = Modifier,
    viewModel: DashboardViewModel = koinViewModel(),
    navigateToDoctorsScreen: () -> Unit,
    navigateToChatScreen: () -> Unit,
    navigateToAppointmentsScreen: () -> Unit,
    navigateToConversation: (String) -> Unit,
    navigateToAppointmentDetails: (String) -> Unit,
    navigateToMedicalRecords: () -> Unit,
    navigateToMedicalRecordDetails: (String) -> Unit,
    navigateToNotifications: () -> Unit,
    navigateToTerms: () -> Unit
){

    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onResume(UserRole.PATIENT)
    }

    PatientDashboardScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when(action){
                DashboardAction.OnNavigateToAppointmentsScreen -> { navigateToAppointmentsScreen() }
                DashboardAction.OnNavigateToChatScreen -> { navigateToChatScreen() }
                DashboardAction.OnNavigateToDoctorsScreen -> { navigateToDoctorsScreen() }
                DashboardAction.OnNavigateToNotifications -> { navigateToNotifications() }
                is DashboardAction.OnConversationClick -> { navigateToConversation(action.conversationId) }
                is DashboardAction.OnAppointmentClick -> { navigateToAppointmentDetails(action.appointmentId) }
                DashboardAction.OnNavigateToMedicalRecords -> { navigateToMedicalRecords() }
                is DashboardAction.OnMedicalRecordClick -> { navigateToMedicalRecordDetails(action.recordId) }
                DashboardAction.OnReadTermsClicked -> { navigateToTerms() }
                DashboardAction.OnAcceptTerms,
                DashboardAction.OnReviewTermsClicked,
                DashboardAction.OnDismissTermsDialog -> { viewModel.onAction(action) }
            }
        }
    )
}

@Composable
fun PatientDashboardScreenRoot(
    modifier: Modifier = Modifier,
    state: DashboardState,
    onAction: (DashboardAction) -> Unit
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
            FindDoctorsButton(
                modifier = Modifier
                    .padding(top = 12.dp, start = 12.dp, end = 12.dp),
                navigateToDoctorsScreen = {
                    onAction(DashboardAction.OnNavigateToDoctorsScreen)
                }
            )
//        ContentBlock(
//            modifier = Modifier
//                .padding(horizontal = 12.dp),
//            title = stringResource(UiRes.string.quick_actions),
//            showSeeAllButton = false,
//            seeAllButtonClicked = {},
//            content = {
//            }
//        )
            RecentConversationsBlock(
                modifier = Modifier
                    .padding(horizontal = 12.dp),
                state = state,
                onSeeAllClick = {
                    onAction(DashboardAction.OnNavigateToChatScreen)
                },
                onConversationClick = { id ->
                    onAction(DashboardAction.OnConversationClick(id))
                }
            )
            AppointmentsBlock(
                modifier = Modifier
                    .padding(horizontal = 12.dp),
                title = stringResource(UiRes.string.upcoming_appointments),
                appointments = state.upcomingAppointments,
                isLoading = state.isLoadingAppointments,
                error = state.appointmentsError,
                role = UserRole.PATIENT,
                onSeeAllClick = {
                    onAction(DashboardAction.OnNavigateToAppointmentsScreen)
                },
                onAppointmentClick = { id ->
                    onAction(DashboardAction.OnAppointmentClick(id))
                }
            )
            MedicalRecordsBlock(
                modifier = Modifier
                    .padding(horizontal = 12.dp),
                records = state.latestRecords,
                isLoading = state.isLoadingRecords,
                error = state.recordsError,
                onSeeAllClick = {
                    onAction(DashboardAction.OnNavigateToMedicalRecords)
                },
                onRecordClick = { id ->
                    onAction(DashboardAction.OnMedicalRecordClick(id))
                }
            )
        }
        TermsBanner(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            visible = state.needsTermsAcceptance && !state.showTermsDialog,
            onReviewClick = { onAction(DashboardAction.OnReviewTermsClicked) }
        )
    }
}

@Preview(
    showBackground = true
)
@Composable
fun PatientDashboardScreenPreview(){
    AppTheme {
        PatientDashboardScreenRoot(
            state = DashboardState(
                user = User(
                    id = "0",
                    email = "test@gmail.com",
                    firstName = "John",
                    lastName = "Doe",
                    role = "Patient",
                    title = "Bc.",
                    createdAt = Clock.System.now()
                )
            ),
            onAction = {}
        )
    }
}