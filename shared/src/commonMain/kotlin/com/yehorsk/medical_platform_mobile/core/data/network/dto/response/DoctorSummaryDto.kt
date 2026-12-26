package com.yehorsk.medical_platform_mobile.core.data.network.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class DoctorSummaryDto(
    val id: String,
    val title: String = "",
    val firstName: String,
    val lastName: String,
    val specialization: String? = null,
    val clinicName: String? = null
)
