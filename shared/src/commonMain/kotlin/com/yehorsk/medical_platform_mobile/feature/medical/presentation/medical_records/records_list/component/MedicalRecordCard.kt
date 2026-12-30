package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.component

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultActivityCard
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultStatusBadge
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordSummary
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.util.toDisplayName
import com.yehorsk.medical_platform_mobile.util.toIcon
import com.yehorsk.medical_platform_mobile.util.toLocalShortDisplay
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.medical_record_attachments
import medicalplatformmobile.shared.generated.resources.record_status_corrected
import medicalplatformmobile.shared.generated.resources.record_status_entered_in_error
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

@Composable
fun MedicalRecordCard(
    record: MedicalRecordSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val details = buildList {
        add(record.doctorName)
        if (record.attachmentCount > 0) {
            add(stringResource(UiRes.string.medical_record_attachments, record.attachmentCount))
        }
    }
    DefaultActivityCard(
        modifier = modifier,
        icon = painterResource(record.type.toIcon()),
        title = record.title,
        details = details,
        timestamp = record.createdAt?.toLocalShortDisplay(),
        onClick = onClick,
        badges = { DefaultStatusBadge(text = record.type.toDisplayName().asString()) },
        footer = {
            when {
                record.status == MedicalRecordStatus.ENTERED_IN_ERROR -> DefaultStatusBadge(
                    text = stringResource(UiRes.string.record_status_entered_in_error),
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                )
                record.correctedAt != null -> DefaultStatusBadge(
                    text = stringResource(UiRes.string.record_status_corrected),
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    )
}

@Preview
@Composable
private fun MedicalRecordCardPreview() {
    AppTheme {
        MedicalRecordCard(
            record = MedicalRecordSummary(
                id = "1",
                title = "Annual check-up",
                type = MedicalRecordType.VISIT,
                doctorId = "d1",
                doctorName = "John Smith",
                appointmentId = "a1",
                createdAt = Instant.parse("2026-11-18T09:30:00Z"),
                attachmentCount = 2,
                correctedAt = Instant.parse("2026-11-20T12:00:00Z")
            ),
            onClick = {}
        )
    }
}
