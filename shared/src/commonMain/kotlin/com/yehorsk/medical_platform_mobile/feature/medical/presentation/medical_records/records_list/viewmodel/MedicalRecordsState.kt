package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordSummary
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordsFilter

data class MedicalRecordsState(
    val records: List<MedicalRecordSummary> = emptyList(),
    val isLoading: Boolean = false,
    val isConnected: Boolean = true,
    val showFilterSheet: Boolean = false,
    val filter: MedicalRecordsFilter = MedicalRecordsFilter(),
    // Edited in the bottom sheet, copied into filter on Apply
    val filterDraft: MedicalRecordsFilter = MedicalRecordsFilter()
) {
    val isFiltering: Boolean
        get() = filter.isActive || filter.search.isNotBlank()
}
