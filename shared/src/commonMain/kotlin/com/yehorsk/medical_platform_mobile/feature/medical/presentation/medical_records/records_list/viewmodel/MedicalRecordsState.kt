package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordSummary

data class MedicalRecordsState(
    val records: List<MedicalRecordSummary> = emptyList(),
    val isLoading: Boolean = false,
    val isConnected: Boolean = true
)
