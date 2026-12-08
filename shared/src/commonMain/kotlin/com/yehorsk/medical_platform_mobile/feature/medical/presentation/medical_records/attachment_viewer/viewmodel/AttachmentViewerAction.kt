package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.viewmodel

sealed interface AttachmentViewerAction {
    data object OnGoBackClicked : AttachmentViewerAction
}
