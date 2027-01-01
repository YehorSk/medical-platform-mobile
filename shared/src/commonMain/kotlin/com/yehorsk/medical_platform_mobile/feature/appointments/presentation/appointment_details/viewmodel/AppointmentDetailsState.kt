package com.yehorsk.medical_platform_mobile.feature.appointments.presentation.appointment_details.viewmodel

import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Appointment
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.AppointmentStatus

data class AppointmentDetailsState(
    val isLoading: Boolean = false,
    val isConnected: Boolean = false,
    val isRefreshing: Boolean = false,
    val appointment: Appointment? = null,
    val showBottomSheet: Boolean = false,
    val pendingStatusChange: AppointmentStatus? = null,
    val hasChanges: Boolean = false,
) {
    fun withLoaded(loaded: Appointment) = copy(
        isLoading = false,
        isRefreshing = false,
        appointment = loaded,
        hasChanges = hasChanges || (appointment != null && appointment != loaded)
    )
}
