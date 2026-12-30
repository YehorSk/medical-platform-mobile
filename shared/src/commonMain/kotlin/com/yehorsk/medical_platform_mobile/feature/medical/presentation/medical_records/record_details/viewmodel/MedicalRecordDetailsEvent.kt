package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel

sealed interface MedicalRecordDetailsEvent {
    data object RecordChanged : MedicalRecordDetailsEvent
}
