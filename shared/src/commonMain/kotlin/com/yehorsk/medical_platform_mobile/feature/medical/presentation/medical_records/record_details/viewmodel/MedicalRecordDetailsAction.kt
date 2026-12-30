package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordAttachment

sealed interface MedicalRecordDetailsAction {
    data object OnGoBackClicked : MedicalRecordDetailsAction
    data class OnShowAnatomyChanged(val value: Boolean) : MedicalRecordDetailsAction
    data class OnRegionSelected(val region: BodyRegion) : MedicalRecordDetailsAction
    data object OnRequestExportClicked : MedicalRecordDetailsAction
    data object OnScreenStarted : MedicalRecordDetailsAction
    data object OnCorrectClicked : MedicalRecordDetailsAction
    data object OnHistoryClicked : MedicalRecordDetailsAction
    data object OnMarkErrorClicked : MedicalRecordDetailsAction
    data class OnErrorReasonChanged(val value: String) : MedicalRecordDetailsAction
    data object OnMarkErrorConfirmed : MedicalRecordDetailsAction
    data object OnMarkErrorDismissed : MedicalRecordDetailsAction
    data class OnAttachmentClicked(val attachment: MedicalRecordAttachment) : MedicalRecordDetailsAction
}
