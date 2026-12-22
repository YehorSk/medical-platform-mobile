package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_viewer

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.NoConnectionBanner
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.component.PdfContent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_viewer.viewmodel.ExportPdfAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_viewer.viewmodel.ExportPdfState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_viewer.viewmodel.ExportPdfViewModel
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.attachment_open_failed
import medicalplatformmobile.shared.generated.resources.export_title
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun ExportPdfScreen(
    modifier: Modifier = Modifier,
    viewModel: ExportPdfViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ExportPdfScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                ExportPdfAction.OnGoBackClicked -> onGoBackClicked()
            }
        }
    )
}

@Composable
fun ExportPdfScreenRoot(
    modifier: Modifier = Modifier,
    state: ExportPdfState,
    onAction: (ExportPdfAction) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.export_title),
            showGoBackButton = true,
            onGoBackClicked = { onAction(ExportPdfAction.OnGoBackClicked) }
        )
        if (!state.isConnected && state.bytes == null) {
            NoConnectionBanner(modifier = Modifier.fillMaxSize())
            return@Column
        }
        Box(modifier = Modifier.fillMaxSize()) {
            val bytes = state.bytes
            when {
                bytes != null -> PdfContent(bytes = bytes)
                state.hasFailed -> DefaultEmptyState(stringResource(UiRes.string.attachment_open_failed))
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
}
