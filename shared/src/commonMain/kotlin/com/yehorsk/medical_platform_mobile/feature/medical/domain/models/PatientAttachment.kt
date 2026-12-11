package com.yehorsk.medical_platform_mobile.feature.medical.domain.models

import kotlin.time.Instant

data class PatientAttachment(
    val id: String,
    val originalFilename: String,
    val contentType: String,
    val kind: AttachmentKind,
    val sizeBytes: Long,
    val status: AttachmentStatus,
    val createdAt: Instant?,
    val recordId: String,
    val recordTitle: String,
    val recordType: MedicalRecordType,
    val recordCreatedAt: Instant?,
    val doctorId: String,
    val doctorName: String
)

enum class AttachmentKind {
    IMAGE,
    PDF,
    DICOM,
    TEXT,
    UNKNOWN;

    companion object {
        val filterable = entries - UNKNOWN
    }
}
