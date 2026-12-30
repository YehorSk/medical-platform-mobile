package com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response

import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request.BodyPartSelectionDto
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import kotlinx.serialization.Serializable

@Serializable
data class MedicalRecordDetailsDto(
    val id: String,
    val title: String,
    val type: MedicalRecordType,
    val diagnosis: String = "",
    val description: String = "",
    val recommendations: String = "",
    val bodyParts: List<BodyPartSelectionDto> = emptyList(),
    val doctorId: String,
    val doctorName: String,
    val patientId: String? = null,
    val patientGender: String? = null,
    val appointmentId: String? = null,
    val createdAt: String,
    val version: Int = 1,
    val status: String = "ACTIVE",
    val correctedAt: String? = null,
    val correctionReason: String? = null,
    val enteredInErrorAt: String? = null,
    val errorReason: String? = null,
    val attachments: List<MedicalRecordAttachmentDto> = emptyList()
)
