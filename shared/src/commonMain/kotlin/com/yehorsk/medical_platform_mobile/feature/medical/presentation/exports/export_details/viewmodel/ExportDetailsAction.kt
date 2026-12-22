package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details.viewmodel

sealed interface ExportDetailsAction {
    data object OnGoBackClicked : ExportDetailsAction
    data object OnOpenPdfClicked : ExportDetailsAction
    data object OnDeleteClicked : ExportDetailsAction
    data object OnDismissDeleteDialog : ExportDetailsAction
    data object OnConfirmDelete : ExportDetailsAction
}
