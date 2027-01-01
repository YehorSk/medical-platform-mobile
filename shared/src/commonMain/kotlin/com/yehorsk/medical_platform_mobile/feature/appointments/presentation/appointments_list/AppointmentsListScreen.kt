package com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultRefreshButton
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.DefaultPagedGrid
import com.yehorsk.medical_platform_mobile.core.ui.components.other.NoConnectionBanner
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Appointment
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.component.AppointmentCard
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.component.AppointmentFilterBottomSheet
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.component.AppointmentsViewTabs
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.component.calendar.AppointmentsCalendar
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel.AppointmentsListAction
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel.AppointmentsListState
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel.AppointmentsListViewModel
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel.AppointmentsViewMode
import kotlinx.coroutines.flow.Flow
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.filter_list_24px
import medicalplatformmobile.shared.generated.resources.filters
import medicalplatformmobile.shared.generated.resources.my_appointments
import medicalplatformmobile.shared.generated.resources.no_appointments
import medicalplatformmobile.shared.generated.resources.no_appointments_match_filters
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AppointmentsListScreen(
    modifier: Modifier = Modifier,
    viewModel: AppointmentsListViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
    onAppointmentClicked: (String) -> Unit,
    role: UserRole
    ){
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME){
        viewModel.onResume()
    }

    AppointmentsListScreenRoot(
        modifier = modifier,
        state = state,
        appointments = viewModel.appointments,
        userRole = role,
        onAction = { action ->
            when(action){
                is AppointmentsListAction.OnGoBackClicked -> onGoBackClicked()
                is AppointmentsListAction.OnAppointmentClicked -> onAppointmentClicked(action.appointmentId)
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun AppointmentsListScreenRoot(
    modifier: Modifier = Modifier,
    state: AppointmentsListState,
    appointments: Flow<PagingData<Appointment>>,
    onAction: (AppointmentsListAction) -> Unit,
    userRole: UserRole
){
    val canShowCalendar = userRole == UserRole.DOCTOR && currentWindowLayout().isExpanded
    val showCalendar = canShowCalendar && state.viewMode == AppointmentsViewMode.CALENDAR

    LaunchedEffect(showCalendar) {
        onAction(AppointmentsListAction.OnCalendarVisibilityChanged(showCalendar))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        AppTopBar(
            title = stringResource(UiRes.string.my_appointments),
            showGoBackButton = true,
            onGoBackClicked = { onAction(AppointmentsListAction.OnGoBackClicked) },
            actions = {
                if (!canShowCalendar) {
                    DefaultRefreshButton(
                        modifier = Modifier.size(30.dp),
                        onClick = { onAction(AppointmentsListAction.OnRefreshClicked) }
                    )
                    Spacer(Modifier.width(8.dp))
                }
                if (!showCalendar) {
                    TopBarFilterButton(
                        isActive = state.filter.isActive,
                        onClick = { onAction(AppointmentsListAction.OnFiltersClicked) }
                    )
                }
            }
        )
        if (canShowCalendar) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppointmentsViewTabs(
                    modifier = Modifier.width(260.dp),
                    selectedMode = state.viewMode,
                    onModeSelected = { onAction(AppointmentsListAction.OnViewModeChanged(it)) }
                )
                Text(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    text = state.calendarError.takeIf { showCalendar }?.toUiText()?.asString().orEmpty(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    maxLines = 2
                )
                DefaultRefreshButton(
                    isRefreshing = state.isRefreshing,
                    enabled = !state.isLoading,
                    onClick = { onAction(AppointmentsListAction.OnRefreshClicked) }
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            if(!state.isConnected){
                NoConnectionBanner(
                    modifier = Modifier.fillMaxSize()
                )
            }else if(showCalendar){
                AppointmentsCalendar(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    mode = state.calendarMode,
                    selectedDate = state.selectedDate,
                    appointments = state.calendarAppointments,
                    daySchedules = state.daySchedules,
                    onModeChange = { onAction(AppointmentsListAction.OnCalendarModeChanged(it)) },
                    onSelectedDateChange = { onAction(AppointmentsListAction.OnSelectedDateChanged(it)) },
                    onDayClick = { onAction(AppointmentsListAction.OnDayClicked(it)) },
                    onAppointmentClick = { onAction(AppointmentsListAction.OnAppointmentClicked(it)) }
                )
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
            }else{
                DefaultPagedGrid(
                    items = appointments.collectAsLazyPagingItems(),
                    itemId = { it.id },
                    emptyText = stringResource(
                        if (state.filter.isActive) UiRes.string.no_appointments_match_filters
                        else UiRes.string.no_appointments
                    ),
                    contentPadding = PaddingValues(),
                    spacing = 0.dp
                ) { appointment ->
                    AppointmentCard(
                        appointment = appointment,
                        role = userRole,
                        onClick = { onAction(AppointmentsListAction.OnAppointmentClicked(appointment.id)) }
                    )
                }
            }
        }
    }
    if (state.showFilterSheet) {
        AppointmentFilterBottomSheet(
            filter = state.filterDraft,
            onDismiss = { onAction(AppointmentsListAction.OnDismissFilters) },
            onStatusClicked = { onAction(AppointmentsListAction.OnStatusClicked(it)) },
            onFromDateChanged = { onAction(AppointmentsListAction.OnFromDateChanged(it)) },
            onToDateChanged = { onAction(AppointmentsListAction.OnToDateChanged(it)) },
            onUpcomingToggled = { onAction(AppointmentsListAction.OnUpcomingToggled(it)) },
            onSortDirectionChanged = { onAction(AppointmentsListAction.OnSortDirectionChanged(it)) },
            onClearClicked = { onAction(AppointmentsListAction.OnClearFilters) },
            onApplyClicked = { onAction(AppointmentsListAction.OnApplyFiltersClicked) }
        )
    }
}

@Composable
private fun TopBarFilterButton(
    isActive: Boolean,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(UiRes.drawable.filter_list_24px),
            contentDescription = stringResource(UiRes.string.filters)
        )
        if (isActive) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(8.dp)
                    .background(MaterialTheme.colorScheme.error, CircleShape)
            )
        }
    }
}