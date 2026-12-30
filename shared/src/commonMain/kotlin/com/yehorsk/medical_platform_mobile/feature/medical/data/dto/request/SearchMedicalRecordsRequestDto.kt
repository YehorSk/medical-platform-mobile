package com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import kotlinx.serialization.Serializable

// All fields optional; from/to are ISO-8601 instants
@Serializable
data class SearchMedicalRecordsRequestDto(
    val patientId: String? = null,
    val search: String? = null,
    val types: List<MedicalRecordType>? = null,
    val doctorId: String? = null,
    val from: String? = null,
    val to: String? = null,
    val hasAttachments: Boolean? = null,
    val includeEnteredInError: Boolean = false,
    val sortDirection: String = "DESC"
)
