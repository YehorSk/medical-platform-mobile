package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer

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
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.NoConnectionBanner
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.component.ImageContent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.component.PdfContent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.component.TextContent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.viewmodel.AttachmentContent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.viewmodel.AttachmentViewerAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.viewmodel.AttachmentViewerState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.attachment_viewer.viewmodel.AttachmentViewerViewModel
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.attachment_open_failed
import medicalplatformmobile.shared.generated.resources.attachment_preview_unsupported
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AttachmentViewerScreen(
    modifier: Modifier = Modifier,
    viewModel: AttachmentViewerViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    AttachmentViewerScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                AttachmentViewerAction.OnGoBackClicked -> onGoBackClicked()
            }
        }
    )
}

@Composable
fun AttachmentViewerScreenRoot(
    modifier: Modifier = Modifier,
    state: AttachmentViewerState,
    onAction: (AttachmentViewerAction) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = state.fileName,
            showGoBackButton = true,
            onGoBackClicked = { onAction(AttachmentViewerAction.OnGoBackClicked) }
        )
        if (!state.isConnected && state.content == null) {
            NoConnectionBanner(modifier = Modifier.fillMaxSize())
            return@Column
        }
        Box(modifier = Modifier.fillMaxSize()) {
            when (val content = state.content) {
                is AttachmentContent.Pdf -> PdfContent(bytes = content.bytes)
                is AttachmentContent.Image -> ImageContent(
                    bitmap = content.bitmap,
                    contentDescription = state.fileName
                )
                is AttachmentContent.Text -> TextContent(text = content.text)
                AttachmentContent.Unsupported -> DefaultEmptyState(
                    stringResource(UiRes.string.attachment_preview_unsupported)
                )
                AttachmentContent.Failed -> DefaultEmptyState(
                    stringResource(UiRes.string.attachment_open_failed)
                )
                null -> {}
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

@Preview
@Composable
private fun AttachmentViewerScreenPreview() {
    AppTheme {
        AttachmentViewerScreenRoot(
            state = AttachmentViewerState(
                fileName = "notes.txt",
                isLoading = false,
                content = AttachmentContent.Text("Blood pressure 120/80")
            ),
            onAction = {}
        )
    }
}
