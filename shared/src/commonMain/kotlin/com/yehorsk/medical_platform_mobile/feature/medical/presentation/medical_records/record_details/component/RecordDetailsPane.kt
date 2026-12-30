package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultNoticeCard
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordAttachment
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.AttachmentCard
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.RecordContent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toFileSize
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsAction
import com.yehorsk.medical_platform_mobile.util.toLocalShortDisplay
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.record_attachments
import medicalplatformmobile.shared.generated.resources.edit_24px
import medicalplatformmobile.shared.generated.resources.history_24px
import medicalplatformmobile.shared.generated.resources.record_correct
import medicalplatformmobile.shared.generated.resources.record_corrected_at
import medicalplatformmobile.shared.generated.resources.record_created_at
import medicalplatformmobile.shared.generated.resources.record_entered_in_error_at
import medicalplatformmobile.shared.generated.resources.record_history
import medicalplatformmobile.shared.generated.resources.record_mark_error
import medicalplatformmobile.shared.generated.resources.record_no_attachments
import medicalplatformmobile.shared.generated.resources.record_reason
import medicalplatformmobile.shared.generated.resources.record_request_export
import medicalplatformmobile.shared.generated.resources.record_status_entered_in_error
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

@Composable
fun RecordDetailsPane(
    record: MedicalRecordDetails,
    canChange: Boolean,
    canExport: Boolean,
    hasHistory: Boolean,
    isRequestingExport: Boolean,
    onAction: (MedicalRecordDetailsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (record.status == MedicalRecordStatus.ENTERED_IN_ERROR) {
            DefaultNoticeCard(
                title = stringResource(UiRes.string.record_status_entered_in_error),
                lines = listOfNotNull(
                    record.enteredInErrorAt?.let {
                        stringResource(UiRes.string.record_entered_in_error_at, it.toLocalShortDisplay())
                    },
                    record.errorReason?.let { stringResource(UiRes.string.record_reason, it) }
                ),
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            )
        }
        RecordContent(
            title = record.title,
            type = record.type,
            doctorName = record.doctorName,
            details = listOfNotNull(
                record.createdAt?.let { stringResource(UiRes.string.record_created_at, it.toLocalShortDisplay()) },
                record.correctedAt?.let { stringResource(UiRes.string.record_corrected_at, it.toLocalShortDisplay()) },
                record.correctionReason?.let { stringResource(UiRes.string.record_reason, it) }
            ),
            diagnosis = record.diagnosis,
            description = record.description,
            recommendations = record.recommendations
        )

        Text(
            modifier = Modifier.padding(top = 4.dp),
            text = stringResource(UiRes.string.record_attachments),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        if (record.attachments.isEmpty()) {
            Text(
                text = stringResource(UiRes.string.record_no_attachments),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            record.attachments.forEach { attachment ->
                AttachmentCard(
                    fileName = attachment.originalFilename,
                    status = attachment.status,
                    details = listOfNotNull(attachment.sizeBytes?.toFileSize()),
                    onClick = { onAction(MedicalRecordDetailsAction.OnAttachmentClicked(attachment)) }
                )
            }
        }
        if (hasHistory) {
            DefaultButton(
                text = stringResource(UiRes.string.record_history),
                leadingIcon = painterResource(UiRes.drawable.history_24px),
                onClick = { onAction(MedicalRecordDetailsAction.OnHistoryClicked) }
            )
        }
        if (canExport) {
            DefaultButton(
                text = stringResource(UiRes.string.record_request_export),
                onClick = { onAction(MedicalRecordDetailsAction.OnRequestExportClicked) },
                loading = isRequestingExport,
                enabled = !isRequestingExport
            )
        }
        if (canChange) {
            DefaultButton(
                text = stringResource(UiRes.string.record_correct),
                leadingIcon = painterResource(UiRes.drawable.edit_24px),
                onClick = { onAction(MedicalRecordDetailsAction.OnCorrectClicked) }
            )
            DefaultButton(
                text = stringResource(UiRes.string.record_mark_error),
                color = MaterialTheme.colorScheme.error,
                textColor = MaterialTheme.colorScheme.onError,
                onClick = { onAction(MedicalRecordDetailsAction.OnMarkErrorClicked) }
            )
        }
    }
}

@Preview
@Composable
private fun RecordDetailsPanePreview() {
    AppTheme {
        RecordDetailsPane(
            record = MedicalRecordDetails(
                id = "1",
                title = "Annual check-up",
                type = MedicalRecordType.VISIT,
                diagnosis = "Healthy",
                description = "",
                recommendations = "Drink more water",
                bodyParts = emptyList(),
                doctorId = "d1",
                doctorName = "John Smith",
                appointmentId = "a1",
                createdAt = Instant.parse("2026-11-18T09:30:00Z"),
                attachments = listOf(
                    MedicalRecordAttachment(
                        id = "f1",
                        originalFilename = "blood_test.pdf",
                        contentType = "application/pdf",
                        sizeBytes = 254_000,
                        status = AttachmentStatus.AVAILABLE,
                        virusName = null
                    )
                ),
                version = 2,
                correctedAt = Instant.parse("2026-11-20T12:00:00Z"),
                correctionReason = "Wrong dose"
            ),
            canChange = true,
            canExport = false,
            hasHistory = true,
            isRequestingExport = false,
            onAction = {}
        )
    }
}
