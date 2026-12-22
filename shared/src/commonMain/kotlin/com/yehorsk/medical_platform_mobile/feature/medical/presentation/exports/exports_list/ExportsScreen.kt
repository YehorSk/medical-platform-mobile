package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.NoConnectionBanner
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportJob
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.ExportStatus
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.component.ExportCard
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel.ExportsAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel.ExportsState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel.ExportsViewModel
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.exports
import medicalplatformmobile.shared.generated.resources.exports_empty
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun ExportsScreen(
    modifier: Modifier = Modifier,
    viewModel: ExportsViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
    onExportClicked: (exportId: String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ExportsScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                ExportsAction.OnGoBackClicked -> onGoBackClicked()
                is ExportsAction.OnExportClicked -> onExportClicked(action.export.id)
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun ExportsScreenRoot(
    modifier: Modifier = Modifier,
    state: ExportsState,
    onAction: (ExportsAction) -> Unit
) {
    val large = currentWindowLayout().isExpanded

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.exports),
            showGoBackButton = true,
            onGoBackClicked = { onAction(ExportsAction.OnGoBackClicked) }
        )
        if (!state.isConnected) {
            NoConnectionBanner(modifier = Modifier.fillMaxSize())
            return@Column
        }
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                !state.isLoading && state.exports.isEmpty() -> DefaultEmptyState(
                    stringResource(UiRes.string.exports_empty)
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(if (large) 24.dp else 12.dp),
                    verticalArrangement = Arrangement.spacedBy(if (large) 20.dp else 10.dp)
                ) {
                    itemsIndexed(state.exports, key = { _, export -> export.id }) { index, export ->
                        ExportCard(
                            export = export,
                            onClick = { onAction(ExportsAction.OnExportClicked(export)) }
                        )
                        if (index == state.exports.lastIndex && state.hasNext) {
                            LaunchedEffect(state.exports.size) {
                                onAction(ExportsAction.OnLoadMore)
                            }
                        }
                    }
                    if (state.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }
                }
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
private fun ExportsScreenPreview() {
    AppTheme {
        ExportsScreenRoot(
            state = ExportsState(
                exports = listOf(
                    ExportJob(
                        id = "e1",
                        status = ExportStatus.READY,
                        medicalRecordId = "r1",
                        createdAt = Instant.parse("2026-12-20T09:30:00Z"),
                        completedAt = Instant.parse("2026-12-20T09:31:00Z"),
                        expiresAt = Instant.parse("2026-12-27T09:31:00Z"),
                        sizeBytes = 184_000
                    ),
                    ExportJob(
                        id = "e2",
                        status = ExportStatus.PENDING,
                        medicalRecordId = "r2",
                        createdAt = Instant.parse("2026-12-21T08:00:00Z"),
                        completedAt = null,
                        expiresAt = null,
                        sizeBytes = null
                    )
                )
            ),
            onAction = {}
        )
    }
}
