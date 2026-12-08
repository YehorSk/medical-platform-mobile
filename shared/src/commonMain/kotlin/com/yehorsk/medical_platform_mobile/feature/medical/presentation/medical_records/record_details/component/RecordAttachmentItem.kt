package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultActivityCard
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultStatusBadge
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordAttachment
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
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
fun RecordAttachmentItem(
    attachment: MedicalRecordAttachment,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isProblem = attachment.status in setOf(
        AttachmentStatus.INFECTED,
        AttachmentStatus.SCAN_FAILED,
        AttachmentStatus.UPLOAD_FAILED
    )
    DefaultActivityCard(
        modifier = modifier,
        icon = painterResource(UiRes.drawable.files_24px),
        title = attachment.originalFilename,
        details = listOfNotNull(attachment.sizeBytes?.toFileSize()),
        highlighted = isProblem,
        onClick = onClick,
        badges = {
            val label = stringResource(attachment.status.toLabel())
            if (isProblem) {
                DefaultStatusBadge(
                    text = label,
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
            } else {
                DefaultStatusBadge(text = label)
            }
        }
    )
}

private fun AttachmentStatus.toLabel(): StringResource = when (this) {
    AttachmentStatus.AVAILABLE -> UiRes.string.attachment_status_available
    AttachmentStatus.PENDING_SCAN -> UiRes.string.attachment_status_pending_scan
    AttachmentStatus.INFECTED -> UiRes.string.attachment_status_infected
    AttachmentStatus.SCAN_FAILED -> UiRes.string.attachment_status_scan_failed
    AttachmentStatus.UPLOAD_FAILED -> UiRes.string.attachment_status_upload_failed
    AttachmentStatus.UNKNOWN -> UiRes.string.attachment_status_unknown
}

private fun Long.toFileSize(): String = when {
    this < 1024 -> "$this B"
    this < 1024 * 1024 -> "${this / 1024} KB"
    else -> "${this * 10 / (1024 * 1024) / 10.0} MB"
}

@Preview
@Composable
private fun RecordAttachmentItemPreview() {
    AppTheme {
        RecordAttachmentItem(
            attachment = MedicalRecordAttachment(
                id = "1",
                originalFilename = "blood_test.pdf",
                contentType = "application/pdf",
                sizeBytes = 254_000,
                status = AttachmentStatus.PENDING_SCAN,
                virusName = null
            ),
            onClick = {}
        )
    }
}
