package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportJob

data class ExportDetailsState(
    val export: ExportJob? = null,
    val isLoading: Boolean = true,
    val isConnected: Boolean = true,
    val showDeleteDialog: Boolean = false,
    val isDeleting: Boolean = false,
    val isDownloading: Boolean = false
)
