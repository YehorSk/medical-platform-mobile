package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.viewmodel

import androidx.compose.ui.graphics.ImageBitmap

data class AttachmentViewerState(
    val fileName: String = "",
    val isLoading: Boolean = true,
    val isConnected: Boolean = true,
    val content: AttachmentContent? = null
)

sealed interface AttachmentContent {
    class Pdf(val bytes: ByteArray) : AttachmentContent
    class Image(val bitmap: ImageBitmap) : AttachmentContent
    class Text(val text: String) : AttachmentContent
    data object Unsupported : AttachmentContent
    data object Failed : AttachmentContent
}
