package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentsFilter

data class MedicalFilesState(
    val isConnected: Boolean = true,
    val showFilterSheet: Boolean = false,
    val filter: AttachmentsFilter = AttachmentsFilter(),
    val filterDraft: AttachmentsFilter = AttachmentsFilter()
) {
    val isFiltering: Boolean
        get() = filter.isActive || filter.search.isNotBlank()
}
