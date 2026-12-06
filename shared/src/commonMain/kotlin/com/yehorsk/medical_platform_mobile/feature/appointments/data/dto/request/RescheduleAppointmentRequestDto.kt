package com.yehorsk.medical_platform_mobile.feature.appointments.data.dto.request

import kotlinx.serialization.Serializable

@Serializable
data class RescheduleAppointmentRequestDto(
    val date: String, // yyyy-MM-dd
    val time: String, // HH:mm
    val note: String? = null // null keeps the current note
)
