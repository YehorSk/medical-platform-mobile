package com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response

import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import kotlinx.datetime.LocalDate
import kotlin.time.Instant

data class MyPatientSummary(
    val relationId: String,
    val patientId: String,
    val title: String,
    val firstName: String,
    val lastName: String,
    val dateOfBirth: LocalDate?,
    val gender: Gender,
    val accessSince: Instant
)
