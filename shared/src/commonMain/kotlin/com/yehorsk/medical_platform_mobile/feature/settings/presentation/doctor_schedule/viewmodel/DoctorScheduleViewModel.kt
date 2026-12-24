package com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.domain.model.WeekDay
import com.yehorsk.medical_platform_mobile.core.domain.service.ScheduleService
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.schedule_updated
import org.jetbrains.compose.resources.getString

class DoctorScheduleViewModel(
    private val scheduleService: ScheduleService
): ViewModel() {

    private val _state = MutableStateFlow(DoctorScheduleUiState())
    val state: StateFlow<DoctorScheduleUiState> = _state.asStateFlow()

    init {
        loadSchedule()
    }

    fun onAction(action: DoctorScheduleAction) {
        when (action) {
            is DoctorScheduleAction.DayChanged -> updateDay(action.day)
            is DoctorScheduleAction.DayClicked -> toggleExpanded(action.weekDay)
            is DoctorScheduleAction.CopyToDays -> copyToDays(action.source, action.targets)
            DoctorScheduleAction.OnRetryClicked -> loadSchedule()
            DoctorScheduleAction.OnSaveClicked -> save()
            DoctorScheduleAction.OnGoBackClicked -> {}
        }
    }

    private fun loadSchedule() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, loadError = null) }
            scheduleService
                .getMySchedule()
                .onSuccess { response ->
                    val schedule = response.data.daySchedule.toWeekUiState()
                    _state.update {
                        it.copy(
                            schedule = schedule,
                            savedSchedule = schedule,
                            isLoading = false
                        )
                    }
                }.onFailure { error ->
                    _state.update { it.copy(isLoading = false, loadError = error.toUiText()) }
                }
        }
    }

    private fun toggleExpanded(weekDay: WeekDay) {
        _state.update { it.copy(expandedDay = if (it.expandedDay == weekDay) null else weekDay) }
    }

    private fun updateDay(updated: DayScheduleUiState) {
        _state.update { current ->
            val wasWorkingDay = current.schedule.any { it.weekDay == updated.weekDay && it.isWorkingDay }
            current.copy(
                schedule = current.schedule.map { if (it.weekDay == updated.weekDay) updated else it },
                expandedDay = when {
                    updated.isWorkingDay && !wasWorkingDay -> updated.weekDay
                    !updated.isWorkingDay && current.expandedDay == updated.weekDay -> null
                    else -> current.expandedDay
                }
            )
        }
    }

    private fun copyToDays(source: DayScheduleUiState, targets: Set<WeekDay>) {
        _state.update { current ->
            current.copy(
                schedule = current.schedule.map { day ->
                    if (day.weekDay in targets) source.copy(weekDay = day.weekDay) else day
                }
            )
        }
    }

    private fun save() {
        if (!_state.value.canSave) return
        val schedule = _state.value.schedule
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            scheduleService
                .updateMySchedule(schedule.toUpdateScheduleRequest())
                .onSuccess {
                    _state.update { it.copy(isSaving = false, savedSchedule = schedule) }
                    SnackbarController.sendEvent(
                        event = SnackbarEvent(
                            message = getString(UiRes.string.schedule_updated)
                        )
                    )
                }.onFailure { error ->
                    _state.update { it.copy(isSaving = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

}
