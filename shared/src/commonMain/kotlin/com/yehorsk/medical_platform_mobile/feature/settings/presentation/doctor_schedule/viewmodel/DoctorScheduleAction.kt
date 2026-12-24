package com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.model.WeekDay

sealed interface DoctorScheduleAction {
    data class DayChanged(val day: DayScheduleUiState) : DoctorScheduleAction
    data class DayClicked(val weekDay: WeekDay) : DoctorScheduleAction
    data class CopyToDays(val source: DayScheduleUiState, val targets: Set<WeekDay>) : DoctorScheduleAction
    data object OnRetryClicked : DoctorScheduleAction
    data object OnSaveClicked : DoctorScheduleAction
    data object OnGoBackClicked : DoctorScheduleAction
}
