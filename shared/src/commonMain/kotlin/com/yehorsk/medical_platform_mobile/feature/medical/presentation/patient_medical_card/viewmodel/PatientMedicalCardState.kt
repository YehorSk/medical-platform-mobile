package com.yehorsk.medical_platform_mobile.feature.medical.presentation.patient_medical_card.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.response.MedicalCard

data class PatientMedicalCardState(
    val medicalCard: MedicalCard? = null,
    val isLoading: Boolean = true
)
