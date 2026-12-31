package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel

import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyHitRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.util.UiText

data class CorrectRecordState(
    val isLoading: Boolean = true,
    val loadError: UiText? = null,
    val form: CorrectRecordForm? = null,
    val savedForm: CorrectRecordForm? = null,
    val reason: String = "",
    val patientGender: Gender = Gender.UNKNOWN,
    val showAnatomy: Boolean = false,
    val selectedRegion: BodyRegion = BodyRegion.FRONT,
    val isSubmitting: Boolean = false,
    val showConflictDialog: Boolean = false
) {
    val hasUnsavedChanges: Boolean
        get() = form?.toCorrection(reason) != savedForm?.toCorrection(reason = "")
}

data class CorrectRecordForm(
    val version: Int,
    val type: MedicalRecordType,
    val title: String,
    val diagnosis: String,
    val description: String,
    val recommendations: String,
    val bodyParts: List<BodyHitRegion>
)
