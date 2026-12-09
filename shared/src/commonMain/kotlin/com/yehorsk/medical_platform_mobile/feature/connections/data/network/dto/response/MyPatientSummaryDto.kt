package com.yehorsk.medical_platform_mobile.feature.connections.data.network.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class MyPatientSummaryDto(
    val relationId: String,
    val patientId: String,
    val title: String = "",
    val firstName: String,
    val lastName: String,
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val accessSince: String
)
