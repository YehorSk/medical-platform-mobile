package com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.data.paging.pagingFlow
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.model.SortDirection
import com.yehorsk.medical_platform_mobile.core.domain.service.ScheduleService
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.AppointmentService
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Appointment
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentsFilter
import com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.component.calendar.visibleDays
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds
import kotlinx.datetime.LocalDate

private const val CALENDAR_PAGE_SIZE = 2000

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class AppointmentsListViewModel(
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver,
    private val appointmentService: AppointmentService,
    private val scheduleService: ScheduleService,
): ViewModel(){

    private var calendarJob: Job? = null
    private var calendarRange: ClosedRange<LocalDate>? = null
    private var scheduleJob: Job? = null
    private var scheduleRequested: Boolean = false
    private var hasResumedOnce: Boolean = false
    private var isCalendarVisible: Boolean = false

    private val reloadTrigger = MutableStateFlow(0)

    private val _uiState = MutableStateFlow(AppointmentsListState())
    val uiState = _uiState.asStateFlow()

    val appointments: Flow<PagingData<Appointment>> = reloadTrigger
        .flatMapLatest {
            val filter = _uiState.value.filter
            pagingFlow(itemId = { it.id }) { page, size ->
                appointmentService.getMyAppointments(filter, page, size)
                    .onFailure { error -> mainLogger.debug("Appointments error: $error") }
            }
        }
        .cachedIn(viewModelScope)

    init {
        observeConnectivity()
    }

    fun onAction(action: AppointmentsListAction) {
        when (action) {
            is AppointmentsListAction.OnCalendarVisibilityChanged -> {
                if (isCalendarVisible == action.visible) return
                isCalendarVisible = action.visible
                if (action.visible) loadDoctorSchedule(force = false)
                loadCalendar(force = false)
            }
            AppointmentsListAction.OnFiltersClicked -> _uiState.update {
                it.copy(showFilterSheet = true, filterDraft = it.filter)
            }
            AppointmentsListAction.OnDismissFilters -> _uiState.update {
                it.copy(showFilterSheet = false)
            }
            is AppointmentsListAction.OnStatusClicked -> _uiState.update { state ->
                val selected = state.filterDraft.statuses
                state.copy(
                    filterDraft = state.filterDraft.copy(
                        statuses = if (action.status in selected) selected - action.status else selected + action.status
                    )
                )
            }
            is AppointmentsListAction.OnFromDateChanged -> _uiState.update {
                it.copy(filterDraft = it.filterDraft.copy(from = action.date))
            }
            is AppointmentsListAction.OnToDateChanged -> _uiState.update {
                it.copy(filterDraft = it.filterDraft.copy(to = action.date))
            }
            is AppointmentsListAction.OnUpcomingToggled -> _uiState.update {
                it.copy(filterDraft = it.filterDraft.copy(upcoming = action.upcoming))
            }
            is AppointmentsListAction.OnSortDirectionChanged -> _uiState.update {
                it.copy(filterDraft = it.filterDraft.copy(sortDirection = action.direction))
            }
            AppointmentsListAction.OnClearFilters -> _uiState.update {
                it.copy(filterDraft = AppointmentsFilter())
            }
            AppointmentsListAction.OnApplyFiltersClicked -> {
                val draft = _uiState.value.filterDraft
                if (draft.hasInvalidRange) return
                _uiState.update { it.copy(filter = draft, showFilterSheet = false) }
                reloadList()
            }
            AppointmentsListAction.OnRefreshClicked -> {
                if (isCalendarVisible) loadCalendar(force = true) else reloadList()
                if (scheduleRequested) loadDoctorSchedule(force = true)
            }
            AppointmentsListAction.OnAppointmentChanged -> {
                reloadList()
                if (!isCalendarVisible) calendarRange = null
            }
            is AppointmentsListAction.OnViewModeChanged -> _uiState.update {
                it.copy(viewMode = action.mode)
            }
            is AppointmentsListAction.OnCalendarModeChanged -> {
                _uiState.update { it.copy(calendarMode = action.mode) }
                loadCalendar(force = false)
            }
            is AppointmentsListAction.OnSelectedDateChanged -> {
                _uiState.update { it.copy(selectedDate = action.date) }
                loadCalendar(force = false)
            }
            is AppointmentsListAction.OnDayClicked -> {
                _uiState.update { it.copy(selectedDate = action.date, calendarMode = CalendarMode.DAY) }
                loadCalendar(force = false)
            }
            // Navigation is handled by the screen
            AppointmentsListAction.OnGoBackClicked,
            is AppointmentsListAction.OnAppointmentClicked -> Unit
        }
    }

    // Only doctors can call /schedules/me, so this runs when the doctor calendar is shown
    private fun loadDoctorSchedule(force: Boolean) {
        if (scheduleJob?.isActive == true) return
        if (!force && _uiState.value.daySchedules.isNotEmpty()) return
        scheduleRequested = true
        scheduleJob = viewModelScope.launch {
            scheduleService
                .getMySchedule()
                .onSuccess { response ->
                    _uiState.update { it.copy(daySchedules = response.data.daySchedule) }
                }
                .onFailure { error ->
                    // The calendar still works with default hours and slot length
                    mainLogger.debug("loadDoctorSchedule failed: $error")
                }
        }
    }

    private fun observeConnectivity() {
        connectivityObserver.isConnected
            .debounce(1.seconds)
            .distinctUntilChanged()
            .onEach { connected ->
                mainLogger.debug("Connectivity = $connected")
                val wasConnected = _uiState.value.isConnected
                _uiState.update { it.copy(isConnected = connected) }
                if (connected && !wasConnected) {
                    reloadList()
                    loadCalendar(force = true)
                }
            }
            .launchIn(viewModelScope)
    }

    fun onResume() {
        if (!hasResumedOnce) {
            hasResumedOnce = true
            return
        }
        loadCalendar(force = true)
    }

    private fun reloadList() {
        reloadTrigger.update { it + 1 }
    }

    private fun loadCalendar(force: Boolean) {
        if (!isCalendarVisible) return
        val state = _uiState.value
        val range = visibleDays(state.calendarMode, state.selectedDate, firstDayOfWeekFromLocale())
        val previousRange = calendarRange
        val isCovered = previousRange != null && range.start in previousRange && range.endInclusive in previousRange
        if (isCovered && !force) return
        val isReload = isCovered && !state.isLoading
        calendarRange = range
        calendarJob?.cancel()
        calendarJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = !isReload, isRefreshing = isReload) }
            if (previousRange != null && !isCovered) delay(300.milliseconds)
            appointmentService
                .getMyAppointments(
                    filter = AppointmentsFilter(
                        from = range.start,
                        to = range.endInclusive,
                        sortDirection = SortDirection.ASC
                    ),
                    page = 0,
                    size = CALENDAR_PAGE_SIZE
                )
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            calendarAppointments = response.content,
                            calendarError = null,
                            isLoading = false,
                            isRefreshing = false
                        )
                    }
                }
                .onFailure { error ->
                    calendarRange = null
                    _uiState.update {
                        it.copy(calendarError = error, isLoading = false, isRefreshing = false)
                    }
                }
        }
    }

}
