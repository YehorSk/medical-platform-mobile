package com.yehorsk.medical_platform_mobile.core.data.network.dto.response

import kotlinx.serialization.Serializable

@Serializable
data class DoctorUserDto(
    val id: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val title: String,
    val phone: String
)
