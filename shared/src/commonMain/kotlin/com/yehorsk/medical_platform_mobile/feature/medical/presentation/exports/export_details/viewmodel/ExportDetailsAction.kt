package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details.viewmodel

import io.github.vinceglb.filekit.PlatformFile

sealed interface ExportDetailsAction {
    data object OnGoBackClicked : ExportDetailsAction
    data object OnOpenPdfClicked : ExportDetailsAction
    data object OnDownloadPdfClicked : ExportDetailsAction
    data class OnSaveLocationSelected(val file: PlatformFile?) : ExportDetailsAction
    data object OnSaveDialogFailed : ExportDetailsAction
    data object OnDeleteClicked : ExportDetailsAction
    data object OnDismissDeleteDialog : ExportDetailsAction
    data object OnConfirmDelete : ExportDetailsAction
}
