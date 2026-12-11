package com.yehorsk.medical_platform_mobile.feature.medical.presentation.patient_medical_card.viewmodel

sealed interface PatientMedicalCardAction {

    data object OnGoBackClicked : PatientMedicalCardAction

    data object OnMedicalRecordsClicked : PatientMedicalCardAction

    data object OnMedicalFilesClicked : PatientMedicalCardAction
}
