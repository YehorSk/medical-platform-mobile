package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.model.SortDirection
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import kotlinx.datetime.LocalDate

sealed interface MedicalRecordsAction {
    data object OnGoBackClicked : MedicalRecordsAction
    data class OnRecordClicked(val recordId: String) : MedicalRecordsAction
    data object OnRecordChanged : MedicalRecordsAction
    data class OnSearchTextChanged(val value: String) : MedicalRecordsAction
    data object OnFiltersClicked : MedicalRecordsAction
    data object OnDismissFilters : MedicalRecordsAction
    data class OnTypeClicked(val type: MedicalRecordType) : MedicalRecordsAction
    data class OnFromDateChanged(val date: LocalDate?) : MedicalRecordsAction
    data class OnToDateChanged(val date: LocalDate?) : MedicalRecordsAction
    data class OnHasAttachmentsToggled(val value: Boolean) : MedicalRecordsAction
    data class OnEnteredInErrorToggled(val value: Boolean) : MedicalRecordsAction
    data class OnSortDirectionChanged(val direction: SortDirection) : MedicalRecordsAction
    data object OnClearFiltersClicked : MedicalRecordsAction
    data object OnApplyFiltersClicked : MedicalRecordsAction
}
