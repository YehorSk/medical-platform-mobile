package com.yehorsk.medical_platform_mobile.feature.medical.domain.models

data class MedicalRecordCorrection(
    val title: String,
    val type: MedicalRecordType,
    val diagnosis: String,
    val description: String,
    val recommendations: String,
    val bodyParts: Set<BodyPartSelection>,
    val reason: String,
    val expectedVersion: Int
)

object MedicalRecordLimits {
    const val TITLE = 255
    const val DIAGNOSIS = 5_000
    const val DESCRIPTION = 10_000
    const val RECOMMENDATIONS = 10_000
    const val REASON = 500
}
