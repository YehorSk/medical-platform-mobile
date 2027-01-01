package com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointments_list.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.model.DaySchedule
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Appointment
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentsFilter
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

data class AppointmentsListState(
    val calendarAppointments: List<Appointment> = emptyList(),
    val calendarError: DataError.Remote? = null,
    val isConnected: Boolean = true,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val daySchedules: List<DaySchedule> = emptyList(),
    val viewMode: AppointmentsViewMode = AppointmentsViewMode.CALENDAR,
    val calendarMode: CalendarMode = CalendarMode.WEEK,
    val selectedDate: LocalDate = Clock.System.todayIn(TimeZone.currentSystemDefault()),
    val filter: AppointmentsFilter = AppointmentsFilter(),
    val filterDraft: AppointmentsFilter = AppointmentsFilter(),
    val showFilterSheet: Boolean = false,
)

enum class AppointmentsViewMode { CALENDAR, LIST }

enum class CalendarMode { MONTH, WEEK, DAY }
