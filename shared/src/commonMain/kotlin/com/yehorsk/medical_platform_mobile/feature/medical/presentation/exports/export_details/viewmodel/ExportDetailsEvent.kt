package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details.viewmodel

sealed interface ExportDetailsEvent {
    data class ChooseSaveLocation(val suggestedName: String) : ExportDetailsEvent
    data class ExportDeleted(val exportId: String) : ExportDetailsEvent
}
