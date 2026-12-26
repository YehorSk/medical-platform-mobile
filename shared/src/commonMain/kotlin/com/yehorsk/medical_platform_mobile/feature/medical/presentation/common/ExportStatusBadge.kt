package com.yehorsk.medical_platform_mobile.feature.medical.presentation.common

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultStatusBadge
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportStatus
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.export_status_expired
import medicalplatformmobile.shared.generated.resources.export_status_failed
import medicalplatformmobile.shared.generated.resources.export_status_pending
import medicalplatformmobile.shared.generated.resources.export_status_ready
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun ExportStatusBadge(
    status: ExportStatus,
    modifier: Modifier = Modifier
) {
    val label = stringResource(status.toLabel())
    if (status == ExportStatus.FAILED) {
        DefaultStatusBadge(
            modifier = modifier,
            text = label,
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError
        )
    } else {
        DefaultStatusBadge(modifier = modifier, text = label)
    }
}

fun ExportStatus.toLabel(): StringResource = when (this) {
    ExportStatus.PENDING -> UiRes.string.export_status_pending
    ExportStatus.READY -> UiRes.string.export_status_ready
    ExportStatus.FAILED -> UiRes.string.export_status_failed
    ExportStatus.EXPIRED -> UiRes.string.export_status_expired
}
