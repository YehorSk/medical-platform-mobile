package com.yehorsk.medical_platform_mobile.feature.medical.data.mappers

import com.yehorsk.medical_platform_mobile.core.data.mappers.toInstantOrNull
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.ExportJobResponseDto
import com.yehorsk.medical_platform_mobile.feature.medical.data.dto.response.ExportStatusDto
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportJob
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportStatus

fun ExportJobResponseDto.toExportJob() = ExportJob(
    id = id,
    status = status.toExportStatus(),
    medicalRecordId = medicalRecordId,
    createdAt = createdAt.toInstantOrNull(),
    completedAt = completedAt?.toInstantOrNull(),
    expiresAt = expiresAt?.toInstantOrNull(),
    sizeBytes = sizeBytes
)

fun ExportStatusDto.toExportStatus() = when (this) {
    ExportStatusDto.PENDING -> ExportStatus.PENDING
    ExportStatusDto.READY -> ExportStatus.READY
    ExportStatusDto.FAILED -> ExportStatus.FAILED
    ExportStatusDto.EXPIRED -> ExportStatus.EXPIRED
}
