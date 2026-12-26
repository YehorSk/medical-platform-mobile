package com.yehorsk.medical_platform_mobile.core.domain.model

data class DoctorSummary(
    val id: String,
    val title: String,
    val firstName: String,
    val lastName: String,
    val specialization: String?,
    val clinicName: String?
)
