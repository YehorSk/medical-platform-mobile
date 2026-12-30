package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel

import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyHitRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordLimits
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordStatus
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.isLongerThan

data class MedicalRecordDetailsState(
    val record: MedicalRecordDetails? = null,
    val patientGender: Gender = Gender.UNKNOWN,
    val isLoading: Boolean = true,
    val isConnected: Boolean = true,
    val isRequestingExport: Boolean = false,
    val showAnatomy: Boolean = false,
    val selectedRegion: BodyRegion = BodyRegion.FRONT,
    val highlightedParts: List<BodyHitRegion> = emptyList(),
    val userId: String? = null,
    val userRole: UserRole? = null,
    val showMarkErrorDialog: Boolean = false,
    val errorReason: String = "",
    val isMarkingError: Boolean = false
) {
    val canChange: Boolean
        get() = record?.status == MedicalRecordStatus.ACTIVE &&
                userRole == UserRole.DOCTOR && record.doctorId == userId

    val canExport: Boolean
        get() = record != null && record.status != MedicalRecordStatus.ENTERED_IN_ERROR &&
                userRole == UserRole.PATIENT

    val hasHistory: Boolean
        get() = record != null && record.version > 1

    val canMarkError: Boolean
        get() = canChange && !isMarkingError && errorReason.isNotBlank() &&
                !errorReason.isLongerThan(MedicalRecordLimits.REASON)
}
