package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultActivityCard
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportJob
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportStatus
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.ExportStatusBadge
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toFileSize
import com.yehorsk.medical_platform_mobile.util.toLocalShortDisplay
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.export_expires_at
import medicalplatformmobile.shared.generated.resources.export_title
import medicalplatformmobile.shared.generated.resources.files_24px
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Instant

@Composable
fun ExportCard(
    export: ExportJob,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    DefaultActivityCard(
        modifier = modifier,
        icon = painterResource(UiRes.drawable.files_24px),
        title = stringResource(UiRes.string.export_title),
        details = listOfNotNull(
            export.expiresAt?.let { stringResource(UiRes.string.export_expires_at, it.toLocalShortDisplay()) },
            export.sizeBytes?.toFileSize()
        ),
        timestamp = export.createdAt?.toLocalShortDisplay(),
        highlighted = export.status == ExportStatus.FAILED,
        onClick = onClick,
        badges = { ExportStatusBadge(status = export.status) }
    )
}

@Preview
@Composable
private fun ExportCardPreview() {
    AppTheme {
        ExportCard(
            export = ExportJob(
                id = "e1",
                status = ExportStatus.READY,
                medicalRecordId = "r1",
                createdAt = Instant.parse("2026-12-20T09:30:00Z"),
                completedAt = Instant.parse("2026-12-20T09:31:00Z"),
                expiresAt = Instant.parse("2026-12-27T09:31:00Z"),
                sizeBytes = 184_000
            ),
            onClick = {}
        )
    }
}
