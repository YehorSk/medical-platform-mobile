package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_version.viewmodel

import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyHitRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordVersionDetails
import com.yehorsk.medical_platform_mobile.util.UiText

data class RecordVersionState(
    val details: MedicalRecordVersionDetails? = null,
    val patientGender: Gender = Gender.UNKNOWN,
    val highlightedParts: List<BodyHitRegion> = emptyList(),
    val selectedRegion: BodyRegion = BodyRegion.FRONT,
    val showAnatomy: Boolean = false,
    val isLoading: Boolean = true,
    val error: UiText? = null
)
