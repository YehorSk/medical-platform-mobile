package com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel

import androidx.compose.runtime.Stable
import com.yehorsk.medical_platform_mobile.core.domain.model.WeekDay
import com.yehorsk.medical_platform_mobile.util.UiText
import java.time.LocalTime

data class DoctorScheduleUiState(
    val schedule: List<DayScheduleUiState> = defaultWeekSchedule(),
    val savedSchedule: List<DayScheduleUiState> = schedule,
    val expandedDay: WeekDay? = null,
    val isLoading: Boolean = false,
    val loadError: UiText? = null,
    val isSaving: Boolean = false,
) {
    val hasUnsavedChanges: Boolean
        get() = schedule != savedSchedule

    val canSave: Boolean
        get() = !isSaving && hasUnsavedChanges && schedule.all { it.error == null }
}

enum class DayScheduleError {
    END_NOT_AFTER_START,
    LUNCH_END_NOT_AFTER_START,
    LUNCH_OUTSIDE_WORKING_HOURS,
}

@Stable
data class DayScheduleUiState(
    val weekDay: WeekDay,
    val isWorkingDay: Boolean = false,
    val startTime: LocalTime? = LocalTime.of(9, 0),
    val endTime: LocalTime? = LocalTime.of(17, 0),
    val slotDurationMinutes: Int = 30,
    val breakBetweenMinutes: Int = 0,
    val hasBreak: Boolean = false,
    val lunchStart: LocalTime? = null,
    val lunchEnd: LocalTime? = null,
) {
    val error: DayScheduleError?
        get() {
            if (!isWorkingDay || startTime == null || endTime == null) return null
            if (endTime <= startTime) return DayScheduleError.END_NOT_AFTER_START
            if (!hasBreak || lunchStart == null || lunchEnd == null) return null
            if (lunchEnd <= lunchStart) return DayScheduleError.LUNCH_END_NOT_AFTER_START
            if (lunchStart < startTime || lunchEnd > endTime) {
                return DayScheduleError.LUNCH_OUTSIDE_WORKING_HOURS
            }
            return null
        }
}

val WEEKEND = setOf(WeekDay.SATURDAY, WeekDay.SUNDAY)

val WEEKDAYS = setOf(
    WeekDay.MONDAY, WeekDay.TUESDAY, WeekDay.WEDNESDAY, WeekDay.THURSDAY, WeekDay.FRIDAY,
)

fun defaultWeekSchedule(): List<DayScheduleUiState> =
    WeekDay.entries.dropLast(1).map { day ->
        DayScheduleUiState(weekDay = day, isWorkingDay = day !in WEEKEND)
    }