package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_history.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordVersion
import com.yehorsk.medical_platform_mobile.util.UiText

data class RecordHistoryState(
    val versions: List<MedicalRecordVersion> = emptyList(),
    val isLoading: Boolean = true,
    val error: UiText? = null
)
