package com.yehorsk.medical_platform_mobile.feature.medical.domain.models

import kotlin.time.Instant

enum class ExportStatus {
    PENDING,
    READY,
    FAILED,
    EXPIRED
}

data class ExportJob(
    val id: String,
    val status: ExportStatus,
    val medicalRecordId: String,
    val createdAt: Instant?,
    val completedAt: Instant?,
    val expiresAt: Instant?,
    val sizeBytes: Long?
)
