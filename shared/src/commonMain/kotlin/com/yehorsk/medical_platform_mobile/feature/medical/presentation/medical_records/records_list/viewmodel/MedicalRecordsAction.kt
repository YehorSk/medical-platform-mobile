package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel

sealed interface MedicalRecordsAction {
    data object OnGoBackClicked : MedicalRecordsAction
}
