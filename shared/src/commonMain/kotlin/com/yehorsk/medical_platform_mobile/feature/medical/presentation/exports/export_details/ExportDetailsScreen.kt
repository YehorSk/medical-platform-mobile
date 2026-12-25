package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultContentCard
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.DestructiveConfirmationDialog
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.NoConnectionBanner
import com.yehorsk.medical_platform_mobile.core.util.ObserveAsEvents
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportJob
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportStatus
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.ExportStatusBadge
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toFileSize
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details.viewmodel.ExportDetailsAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details.viewmodel.ExportDetailsEvent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details.viewmodel.ExportDetailsState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details.viewmodel.ExportDetailsViewModel
import com.yehorsk.medical_platform_mobile.util.toLocalShortDisplay
import com.yehorsk.theme.AppTheme
import io.github.vinceglb.filekit.dialogs.FileKitDialogSettings
import io.github.vinceglb.filekit.dialogs.compose.rememberFileSaverLauncher
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.cancel_btn
import medicalplatformmobile.shared.generated.resources.export_completed_at
import medicalplatformmobile.shared.generated.resources.export_delete
import medicalplatformmobile.shared.generated.resources.export_delete_dialog_description
import medicalplatformmobile.shared.generated.resources.export_delete_dialog_title
import medicalplatformmobile.shared.generated.resources.export_details
import medicalplatformmobile.shared.generated.resources.export_download_note
import medicalplatformmobile.shared.generated.resources.export_download_pdf
import medicalplatformmobile.shared.generated.resources.export_expires_at
import medicalplatformmobile.shared.generated.resources.export_not_found
import medicalplatformmobile.shared.generated.resources.export_open_pdf
import medicalplatformmobile.shared.generated.resources.export_size
import medicalplatformmobile.shared.generated.resources.export_title
import medicalplatformmobile.shared.generated.resources.files_24px
import medicalplatformmobile.shared.generated.resources.record_created_at
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun ExportDetailsScreen(
    modifier: Modifier = Modifier,
    viewModel: ExportDetailsViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
    onOpenPdf: (exportId: String) -> Unit,
    onExportDeleted: (exportId: String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val saveLauncher = rememberFileSaverLauncher(
        dialogSettings = FileKitDialogSettings.createDefault(),
        onError = { viewModel.onAction(ExportDetailsAction.OnSaveDialogFailed) },
        onResult = { viewModel.onAction(ExportDetailsAction.OnSaveLocationSelected(it)) }
    )

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is ExportDetailsEvent.ChooseSaveLocation -> saveLauncher.launch(
                suggestedName = event.suggestedName,
                defaultExtension = "pdf"
            )
            is ExportDetailsEvent.ExportDeleted -> onExportDeleted(event.exportId)
        }
    }

    ExportDetailsScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                ExportDetailsAction.OnGoBackClicked -> onGoBackClicked()
                ExportDetailsAction.OnOpenPdfClicked -> {
                    val export = state.export
                    if (export != null && export.status == ExportStatus.READY) onOpenPdf(export.id)
                }
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun ExportDetailsScreenRoot(
    modifier: Modifier = Modifier,
    state: ExportDetailsState,
    onAction: (ExportDetailsAction) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.export_details),
            showGoBackButton = true,
            onGoBackClicked = { onAction(ExportDetailsAction.OnGoBackClicked) }
        )
        if (!state.isConnected) {
            NoConnectionBanner(modifier = Modifier.fillMaxSize())
            return@Column
        }
        Box(modifier = Modifier.fillMaxSize()) {
            val export = state.export
            when {
                export != null -> ExportDetailsContent(
                    export = export,
                    isDeleting = state.isDeleting,
                    isDownloading = state.isDownloading,
                    onAction = onAction
                )
                !state.isLoading -> DefaultEmptyState(stringResource(UiRes.string.export_not_found))
            }
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
    if (state.showDeleteDialog) {
        DestructiveConfirmationDialog(
            title = stringResource(UiRes.string.export_delete_dialog_title),
            description = stringResource(UiRes.string.export_delete_dialog_description),
            confirmButtonText = stringResource(UiRes.string.export_delete),
            isConfirmLoading = state.isDeleting,
            isConfirmEnabled = !state.isDeleting,
            cancelButtonText = stringResource(UiRes.string.cancel_btn),
            onConfirmClick = { onAction(ExportDetailsAction.OnConfirmDelete) },
            onCancelClick = { onAction(ExportDetailsAction.OnDismissDeleteDialog) },
            onDismiss = { onAction(ExportDetailsAction.OnDismissDeleteDialog) }
        )
    }
}

@Composable
private fun ExportDetailsContent(
    export: ExportJob,
    isDeleting: Boolean,
    isDownloading: Boolean,
    onAction: (ExportDetailsAction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        DefaultContentCard(
            title = stringResource(UiRes.string.export_title),
            leadingIcon = painterResource(UiRes.drawable.files_24px)
        ) {
            ExportStatusBadge(status = export.status)
            export.createdAt?.let {
                DetailText(stringResource(UiRes.string.record_created_at, it.toLocalShortDisplay()))
            }
            export.completedAt?.let {
                DetailText(stringResource(UiRes.string.export_completed_at, it.toLocalShortDisplay()))
            }
            export.expiresAt?.let {
                DetailText(stringResource(UiRes.string.export_expires_at, it.toLocalShortDisplay()))
            }
            export.sizeBytes?.let {
                DetailText(stringResource(UiRes.string.export_size, it.toFileSize()))
            }
        }
        if (export.status == ExportStatus.READY) {
            DefaultButton(
                text = stringResource(UiRes.string.export_open_pdf),
                onClick = { onAction(ExportDetailsAction.OnOpenPdfClicked) },
                enabled = !isDeleting
            )
            DefaultButton(
                text = stringResource(UiRes.string.export_download_pdf),
                onClick = { onAction(ExportDetailsAction.OnDownloadPdfClicked) },
                loading = isDownloading,
                enabled = !isDeleting && !isDownloading
            )
            DetailText(stringResource(UiRes.string.export_download_note))
        }
        DefaultButton(
            text = stringResource(UiRes.string.export_delete),
            color = MaterialTheme.colorScheme.error,
            textColor = MaterialTheme.colorScheme.onError,
            onClick = { onAction(ExportDetailsAction.OnDeleteClicked) },
            enabled = !isDeleting && !isDownloading
        )
    }
}

@Composable
private fun DetailText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Preview
@Composable
private fun ExportDetailsScreenPreview() {
    AppTheme {
        ExportDetailsScreenRoot(
            state = ExportDetailsState(
                isLoading = false,
                export = ExportJob(
                    id = "e1",
                    status = ExportStatus.READY,
                    medicalRecordId = "r1",
                    createdAt = Instant.parse("2026-12-20T09:30:00Z"),
                    completedAt = Instant.parse("2026-12-20T09:31:00Z"),
                    expiresAt = Instant.parse("2026-12-27T09:31:00Z"),
                    sizeBytes = 184_000
                )
            ),
            onAction = {}
        )
    }
}
