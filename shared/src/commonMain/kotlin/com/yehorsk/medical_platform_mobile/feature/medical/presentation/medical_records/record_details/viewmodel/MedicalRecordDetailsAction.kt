package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordAttachment

sealed interface MedicalRecordDetailsAction {
    data object OnGoBackClicked : MedicalRecordDetailsAction
    data class OnShowAnatomyChanged(val value: Boolean) : MedicalRecordDetailsAction
    data class OnRegionSelected(val region: BodyRegion) : MedicalRecordDetailsAction
    data object OnRequestExportClicked : MedicalRecordDetailsAction
    data class OnAttachmentClicked(val attachment: MedicalRecordAttachment) : MedicalRecordDetailsAction
}
