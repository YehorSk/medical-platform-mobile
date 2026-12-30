package com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response

import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request.BodyPartSelectionDto
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import kotlinx.serialization.Serializable

@Serializable
data class MedicalRecordVersionDto(
    val number: Int,
    val current: Boolean,
    val createdAt: String,
    val doctorId: String,
    val doctorName: String,
    val reason: String? = null
)

@Serializable
data class MedicalRecordVersionDetailsDto(
    val version: MedicalRecordVersionDto,
    val title: String,
    val type: MedicalRecordType,
    val diagnosis: String = "",
    val description: String = "",
    val recommendations: String = "",
    val bodyParts: List<BodyPartSelectionDto> = emptyList()
)
