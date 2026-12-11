package com.yehorsk.medical_platform_mobile.feature.medical.presentation.common

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultActivityCard
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultStatusBadge
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentKind
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentStatus
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.attachment_kind_dicom
import medicalplatformmobile.shared.generated.resources.attachment_kind_image
import medicalplatformmobile.shared.generated.resources.attachment_kind_other
import medicalplatformmobile.shared.generated.resources.attachment_kind_pdf
import medicalplatformmobile.shared.generated.resources.attachment_kind_text
import medicalplatformmobile.shared.generated.resources.attachment_status_available
import medicalplatformmobile.shared.generated.resources.attachment_status_infected
import medicalplatformmobile.shared.generated.resources.attachment_status_pending_scan
import medicalplatformmobile.shared.generated.resources.attachment_status_scan_failed
import medicalplatformmobile.shared.generated.resources.attachment_status_unknown
import medicalplatformmobile.shared.generated.resources.attachment_status_upload_failed
import medicalplatformmobile.shared.generated.resources.files_24px
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun AttachmentCard(
    fileName: String,
    status: AttachmentStatus,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    details: List<String> = emptyList(),
    timestamp: String? = null,
    extraBadges: @Composable RowScope.() -> Unit = {}
) {
    val isProblem = status.isProblem
    DefaultActivityCard(
        modifier = modifier,
        icon = painterResource(UiRes.drawable.files_24px),
        title = fileName,
        details = details,
        timestamp = timestamp,
        highlighted = isProblem,
        onClick = onClick,
        badges = {
            val label = stringResource(status.toLabel())
            if (isProblem) {
                DefaultStatusBadge(
                    text = label,
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            } else {
                DefaultStatusBadge(text = label)
            }
            extraBadges()
        }
    )
}

val AttachmentStatus.isProblem: Boolean
    get() = this == AttachmentStatus.INFECTED ||
        this == AttachmentStatus.SCAN_FAILED ||
        this == AttachmentStatus.UPLOAD_FAILED

fun AttachmentStatus.toLabel(): StringResource = when (this) {
    AttachmentStatus.AVAILABLE -> UiRes.string.attachment_status_available
    AttachmentStatus.PENDING_SCAN -> UiRes.string.attachment_status_pending_scan
    AttachmentStatus.INFECTED -> UiRes.string.attachment_status_infected
    AttachmentStatus.SCAN_FAILED -> UiRes.string.attachment_status_scan_failed
    AttachmentStatus.UPLOAD_FAILED -> UiRes.string.attachment_status_upload_failed
    AttachmentStatus.UNKNOWN -> UiRes.string.attachment_status_unknown
}

fun AttachmentKind.toLabel(): StringResource = when (this) {
    AttachmentKind.IMAGE -> UiRes.string.attachment_kind_image
    AttachmentKind.PDF -> UiRes.string.attachment_kind_pdf
    AttachmentKind.DICOM -> UiRes.string.attachment_kind_dicom
    AttachmentKind.TEXT -> UiRes.string.attachment_kind_text
    AttachmentKind.UNKNOWN -> UiRes.string.attachment_kind_other
}

fun Long.toFileSize(): String = when {
    this < 1024 -> "$this B"
    this < 1024 * 1024 -> "${this / 1024} KB"
    else -> "${this * 10 / (1024 * 1024) / 10.0} MB"
}

@Preview
@Composable
private fun AttachmentCardPreview() {
    AppTheme {
        AttachmentCard(
            fileName = "blood_test.pdf",
            status = AttachmentStatus.PENDING_SCAN,
            details = listOf(254_000L.toFileSize()),
            onClick = {}
        )
    }
}
