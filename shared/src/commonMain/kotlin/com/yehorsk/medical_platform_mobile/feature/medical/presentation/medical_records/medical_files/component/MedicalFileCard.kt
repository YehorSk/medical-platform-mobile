package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultStatusBadge
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentKind
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.PatientAttachment
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.AttachmentCard
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toFileSize
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toLabel
import com.yehorsk.medical_platform_mobile.util.toDisplayName
import com.yehorsk.medical_platform_mobile.util.toLocalShortDisplay
import com.yehorsk.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

@Composable
fun MedicalFileCard(
    file: PatientAttachment,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    AttachmentCard(
        modifier = modifier,
        fileName = file.originalFilename,
        status = file.status,
        details = listOf(
            file.recordTitle,
            file.doctorName,
            "${stringResource(file.kind.toLabel())} · ${file.sizeBytes.toFileSize()}"
        ),
        timestamp = file.createdAt?.toLocalShortDisplay(),
        onClick = onClick,
//        extraBadges = { DefaultStatusBadge(text = file.recordType.toDisplayName().asString()) }
    )
}

@Preview
@Composable
private fun MedicalFileCardPreview() {
    AppTheme {
        MedicalFileCard(
            file = PatientAttachment(
                id = "1",
                originalFilename = "blood_test.pdf",
                contentType = "application/pdf",
                kind = AttachmentKind.PDF,
                sizeBytes = 254_000,
                status = AttachmentStatus.AVAILABLE,
                createdAt = Instant.parse("2026-11-18T09:30:00Z"),
                recordId = "r1",
                recordTitle = "Blood test",
                recordType = MedicalRecordType.LAB_RESULT,
                recordCreatedAt = Instant.parse("2026-11-18T09:30:00Z"),
                doctorId = "d1",
                doctorName = "Anna Novak"
            ),
            onClick = {}
        )
    }
}
