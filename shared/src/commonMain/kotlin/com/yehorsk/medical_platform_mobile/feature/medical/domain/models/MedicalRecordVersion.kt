package com.yehorsk.medical_platform_mobile.feature.medical.domain.models

import kotlin.time.Instant

data class MedicalRecordVersion(
    val number: Int,
    val isCurrent: Boolean,
    val createdAt: Instant?,
    val doctorName: String,
    val reason: String?
)

data class MedicalRecordVersionDetails(
    val version: MedicalRecordVersion,
    val title: String,
    val type: MedicalRecordType,
    val diagnosis: String,
    val description: String,
    val recommendations: String,
    val bodyParts: List<BodyPartSelection>
)
