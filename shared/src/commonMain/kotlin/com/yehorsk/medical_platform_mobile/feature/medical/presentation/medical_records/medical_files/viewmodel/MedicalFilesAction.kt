package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.model.SortDirection
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentKind
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.PatientAttachment
import kotlinx.datetime.LocalDate

sealed interface MedicalFilesAction {
    data object OnGoBackClicked : MedicalFilesAction
    data class OnFileClicked(val file: PatientAttachment) : MedicalFilesAction
    data class OnSearchTextChanged(val value: String) : MedicalFilesAction
    data object OnFiltersClicked : MedicalFilesAction
    data object OnDismissFilters : MedicalFilesAction
    data class OnRecordTypeClicked(val type: MedicalRecordType) : MedicalFilesAction
    data class OnKindClicked(val kind: AttachmentKind) : MedicalFilesAction
    data class OnStatusClicked(val status: AttachmentStatus) : MedicalFilesAction
    data class OnFromDateChanged(val date: LocalDate?) : MedicalFilesAction
    data class OnToDateChanged(val date: LocalDate?) : MedicalFilesAction
    data class OnSortDirectionChanged(val direction: SortDirection) : MedicalFilesAction
    data object OnClearFiltersClicked : MedicalFilesAction
    data object OnApplyFiltersClicked : MedicalFilesAction
}
