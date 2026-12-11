package com.yehorsk.medical_platform_mobile.feature.medical.data.dto.request

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import kotlinx.serialization.Serializable

@Serializable
data class SearchAttachmentsRequestDto(
    val patientId: String? = null,
    val recordTypes: List<MedicalRecordType>? = null,
    val kinds: List<String>? = null,
    val statuses: List<String>? = null,
    val from: String? = null,
    val to: String? = null,
    val search: String? = null,
    val sortDirection: String = "DESC"
)
