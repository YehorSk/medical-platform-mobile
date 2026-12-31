package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_card.viewmodel

import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.BloodType
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.InsuranceCompany
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.response.MedicalCard
import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

data class MedicalCardState(
    val form: MedicalCardForm = MedicalCardForm(),
    val isConnected: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isFormValid: Boolean = false,
    val error: String? = null,
    val genderError: String = "",
    val showUpdateConfirmation: Boolean = false,
    val medicalCard: MedicalCard? = null
) {
    val hasUnsavedChanges: Boolean
        get() = form != (medicalCard?.toForm() ?: MedicalCardForm())
}

@Serializable
data class MedicalCardForm(
    val gender: Gender? = null,
    val bloodType: BloodType? = null,
    val insuranceCompany: InsuranceCompany ?= null,
    val insuranceNumber: String = "",
    val dateOfBirth: LocalDate? = null
)

fun MedicalCard.toForm() = MedicalCardForm(
    gender = gender.takeIf { it != Gender.UNKNOWN },
    bloodType = bloodType,
    insuranceCompany = insuranceProvider,
    insuranceNumber = insuranceNumber ?: "",
    dateOfBirth = dateOfBirth
)
