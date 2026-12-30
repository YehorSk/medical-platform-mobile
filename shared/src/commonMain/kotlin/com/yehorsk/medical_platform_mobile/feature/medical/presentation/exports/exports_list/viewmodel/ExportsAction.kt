package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportJob

sealed interface ExportsAction {
    data object OnGoBackClicked : ExportsAction
    data class OnExportClicked(val export: ExportJob) : ExportsAction
    data object OnLoadMore : ExportsAction
    data class OnExportDeleted(val exportId: String) : ExportsAction
}
