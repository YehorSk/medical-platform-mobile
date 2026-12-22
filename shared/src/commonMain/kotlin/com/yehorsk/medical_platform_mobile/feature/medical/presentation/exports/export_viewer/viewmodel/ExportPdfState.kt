package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_viewer.viewmodel

data class ExportPdfState(
    val isLoading: Boolean = true,
    val isConnected: Boolean = true,
    val bytes: ByteArray? = null,
    val hasFailed: Boolean = false
)
