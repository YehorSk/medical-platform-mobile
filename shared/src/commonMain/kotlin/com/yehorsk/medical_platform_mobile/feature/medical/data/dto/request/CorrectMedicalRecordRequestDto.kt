package com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import kotlinx.serialization.Serializable

@Serializable
data class CorrectMedicalRecordRequestDto(
    val title: String,
    val type: MedicalRecordType,
    val diagnosis: String,
    val description: String,
    val recommendations: String,
    val bodyParts: Set<BodyPartSelectionDto>,
    val reason: String,
    val expectedVersion: Int
)

@Serializable
data class MarkEnteredInErrorRequestDto(
    val reason: String,
    val expectedVersion: Int
)
