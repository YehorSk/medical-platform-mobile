package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel

import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportJob

data class ExportsState(
    val exports: List<ExportJob> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isConnected: Boolean = true,
    val nextPage: Int = 0,
    val hasNext: Boolean = false
)
