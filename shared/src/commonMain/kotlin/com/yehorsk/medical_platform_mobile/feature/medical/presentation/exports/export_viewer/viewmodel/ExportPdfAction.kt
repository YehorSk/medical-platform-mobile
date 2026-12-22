package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_viewer.viewmodel

sealed interface ExportPdfAction {
    data object OnGoBackClicked : ExportPdfAction
}
