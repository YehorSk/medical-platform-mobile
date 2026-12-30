package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel

sealed interface CorrectRecordEvent {
    data object RecordCorrected : CorrectRecordEvent
}
