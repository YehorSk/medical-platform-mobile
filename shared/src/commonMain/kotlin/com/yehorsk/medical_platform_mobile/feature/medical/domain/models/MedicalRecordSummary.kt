package com.yehorsk.medical_platform_mobile.feature.medical.domain.models

import kotlin.time.Instant

data class MedicalRecordSummary(
    val id: String,
    val title: String,
    val type: MedicalRecordType,
    val doctorId: String,
    val doctorName: String,
    val appointmentId: String?,
    val createdAt: Instant?,
    val attachmentCount: Int,
    val status: MedicalRecordStatus = MedicalRecordStatus.ACTIVE,
    val correctedAt: Instant? = null
)
