package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel

import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyHitRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordDetails

data class MedicalRecordDetailsState(
    val record: MedicalRecordDetails? = null,
    val patientGender: Gender = Gender.UNKNOWN,
    val isLoading: Boolean = true,
    val isConnected: Boolean = true,
    val isRequestingExport: Boolean = false,
    val showAnatomy: Boolean = false,
    val selectedRegion: BodyRegion = BodyRegion.FRONT,
    val highlightedParts: List<BodyHitRegion> = emptyList()
)
