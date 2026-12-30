package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_history.viewmodel

sealed interface RecordHistoryAction {
    data object OnGoBackClicked : RecordHistoryAction
    data object OnRetryClicked : RecordHistoryAction
    data class OnVersionClicked(val number: Int) : RecordHistoryAction
}
