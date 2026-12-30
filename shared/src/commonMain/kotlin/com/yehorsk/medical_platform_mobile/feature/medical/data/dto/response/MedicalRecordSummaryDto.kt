package com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import kotlinx.serialization.Serializable

@Serializable
data class MedicalRecordSummaryDto(
    val id: String,
    val title: String,
    val type: MedicalRecordType,
    val doctorId: String,
    val doctorName: String,
    val appointmentId: String? = null,
    val createdAt: String,
    val attachmentCount: Int = 0,
    val status: String = "ACTIVE",
    val correctedAt: String? = null
)
