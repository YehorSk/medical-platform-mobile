package com.yehorsk.medical_platform_mobile.feature.medical.presentation.common

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyHitRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordLimits
import com.yehorsk.medical_platform_mobile.util.UiText
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.record_error_body_part_required
import medicalplatformmobile.shared.generated.resources.record_error_diagnosis_required
import medicalplatformmobile.shared.generated.resources.record_error_text_too_long
import medicalplatformmobile.shared.generated.resources.record_error_title_required

fun recordFormError(
    title: String,
    diagnosis: String,
    description: String,
    recommendations: String,
    bodyParts: List<BodyHitRegion>
): UiText? = when {
    title.isBlank() -> UiText.Resource(UiRes.string.record_error_title_required)
    diagnosis.isBlank() -> UiText.Resource(UiRes.string.record_error_diagnosis_required)
    title.isLongerThan(MedicalRecordLimits.TITLE) ||
            diagnosis.isLongerThan(MedicalRecordLimits.DIAGNOSIS) ||
            description.isLongerThan(MedicalRecordLimits.DESCRIPTION) ||
            recommendations.isLongerThan(MedicalRecordLimits.RECOMMENDATIONS) ->
        UiText.Resource(UiRes.string.record_error_text_too_long)
    bodyParts.isEmpty() -> UiText.Resource(UiRes.string.record_error_body_part_required)
    else -> null
}
