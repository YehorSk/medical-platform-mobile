package com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import kotlinx.serialization.Serializable

@Serializable
data class PatientAttachmentDto(
    val id: String,
    val originalFilename: String,
    val contentType: String,
    val kind: String? = null,
    val sizeBytes: Long,
    val status: String,
    val createdAt: String,
    val recordId: String,
    val recordTitle: String,
    val recordType: MedicalRecordType,
    val recordCreatedAt: String,
    val doctorId: String,
    val doctorName: String
)
