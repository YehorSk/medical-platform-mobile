package com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response

import kotlinx.serialization.Serializable

@Serializable
enum class ExportStatusDto {
    PENDING,
    READY,
    FAILED,
    EXPIRED
}

@Serializable
data class ExportJobResponseDto(
    val id: String,
    val status: ExportStatusDto,
    val medicalRecordId: String,
    val createdAt: String,
    val completedAt: String? = null,
    val expiresAt: String? = null,
    val sizeBytes: Long? = null
)
