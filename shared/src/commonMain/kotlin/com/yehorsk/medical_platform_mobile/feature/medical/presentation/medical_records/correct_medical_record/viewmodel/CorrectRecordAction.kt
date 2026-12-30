package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyHitRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType

sealed interface CorrectRecordAction {
    data object OnGoBackClicked : CorrectRecordAction
    data object OnRetryClicked : CorrectRecordAction
    data class OnShowAnatomyChanged(val value: Boolean) : CorrectRecordAction
    data class OnRegionSelected(val region: BodyRegion) : CorrectRecordAction
    data class OnBodyPartSelected(val part: BodyHitRegion) : CorrectRecordAction
    data class OnTypeSelected(val type: MedicalRecordType) : CorrectRecordAction
    data class OnTitleChanged(val value: String) : CorrectRecordAction
    data class OnDiagnosisChanged(val value: String) : CorrectRecordAction
    data class OnDescriptionChanged(val value: String) : CorrectRecordAction
    data class OnRecommendationsChanged(val value: String) : CorrectRecordAction
    data class OnReasonChanged(val value: String) : CorrectRecordAction
    data object OnSaveClicked : CorrectRecordAction
    data object OnLoadLatestClicked : CorrectRecordAction
    data object OnKeepTextClicked : CorrectRecordAction
}
