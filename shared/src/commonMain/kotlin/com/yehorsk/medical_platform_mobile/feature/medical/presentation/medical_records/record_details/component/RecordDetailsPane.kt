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
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultContentCard
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultStatusBadge
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordAttachment
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.AttachmentCard
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toFileSize
import com.yehorsk.medical_platform_mobile.util.toDisplayName
import com.yehorsk.medical_platform_mobile.util.toIcon
import com.yehorsk.medical_platform_mobile.util.toLocalShortDisplay
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.record_attachments
import medicalplatformmobile.shared.generated.resources.record_created_at
import medicalplatformmobile.shared.generated.resources.record_description
import medicalplatformmobile.shared.generated.resources.record_diagnosis
import medicalplatformmobile.shared.generated.resources.record_request_export
import medicalplatformmobile.shared.generated.resources.record_no_attachments
import medicalplatformmobile.shared.generated.resources.record_not_specified
import medicalplatformmobile.shared.generated.resources.record_recommendations
import medicalplatformmobile.shared.generated.resources.record_updated_at
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

@Composable
fun RecordDetailsPane(
    record: MedicalRecordDetails,
    onAttachmentClicked: (MedicalRecordAttachment) -> Unit,
    isRequestingExport: Boolean,
    onRequestExportClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DefaultContentCard(
            title = record.title,
            leadingIcon = painterResource(record.type.toIcon())
        ) {
            DefaultStatusBadge(text = record.type.toDisplayName().asString())
            Text(
                text = record.doctorName,
                style = MaterialTheme.typography.bodyLarge
            )
            record.createdAt?.let {
                Text(
                    text = stringResource(UiRes.string.record_created_at, it.toLocalShortDisplay()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            record.updatedAt?.let {
                Text(
                    text = stringResource(UiRes.string.record_updated_at, it.toLocalShortDisplay()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        TextSection(title = UiRes.string.record_diagnosis, text = record.diagnosis)
        TextSection(title = UiRes.string.record_description, text = record.description)
        TextSection(title = UiRes.string.record_recommendations, text = record.recommendations)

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
                    onClick = { onAttachmentClicked(attachment) }
                )
            }
        }
        DefaultButton(
            modifier = Modifier.padding(top = 4.dp),
            text = stringResource(UiRes.string.record_request_export),
            onClick = onRequestExportClicked,
            loading = isRequestingExport,
            enabled = !isRequestingExport
        )
    }
}

@Composable
private fun TextSection(title: StringResource, text: String) {
    DefaultContentCard(title = stringResource(title)) {
        Text(
            text = text.ifBlank { stringResource(UiRes.string.record_not_specified) },
            style = MaterialTheme.typography.bodyMedium,
            color = if (text.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant
            else MaterialTheme.colorScheme.onSurface
        )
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
                updatedAt = null,
                attachments = listOf(
                    MedicalRecordAttachment(
                        id = "f1",
                        originalFilename = "blood_test.pdf",
                        contentType = "application/pdf",
                        sizeBytes = 254_000,
                        status = AttachmentStatus.AVAILABLE,
                        virusName = null
                    )
                )
            ),
            onAttachmentClicked = {},
            isRequestingExport = false,
            onRequestExportClicked = {}
        )
    }
}
