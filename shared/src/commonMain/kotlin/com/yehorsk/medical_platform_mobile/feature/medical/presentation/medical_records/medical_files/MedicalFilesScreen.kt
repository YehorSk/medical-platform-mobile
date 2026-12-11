package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultFilterButton
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.NoConnectionBanner
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultTextField
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentKind
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.PatientAttachment
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.component.MedicalFileCard
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.component.MedicalFilesFilterBottomSheet
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.viewmodel.MedicalFilesAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.viewmodel.MedicalFilesState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.viewmodel.MedicalFilesViewModel
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.my_files
import medicalplatformmobile.shared.generated.resources.my_files_empty
import medicalplatformmobile.shared.generated.resources.my_files_no_results
import medicalplatformmobile.shared.generated.resources.search_24px
import medicalplatformmobile.shared.generated.resources.search_files
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun MedicalFilesScreen(
    modifier: Modifier = Modifier,
    viewModel: MedicalFilesViewModel = koinViewModel(),
    title: String,
    onGoBackClicked: () -> Unit,
    onOpenFile: (PatientAttachment) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MedicalFilesScreenRoot(
        modifier = modifier,
        title = title,
        state = state,
        onAction = { action ->
            when (action) {
                MedicalFilesAction.OnGoBackClicked -> onGoBackClicked()
                is MedicalFilesAction.OnFileClicked -> {
                    if (action.file.status == AttachmentStatus.AVAILABLE) {
                        onOpenFile(action.file)
                    }
                }
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun MedicalFilesScreenRoot(
    modifier: Modifier = Modifier,
    title: String,
    state: MedicalFilesState,
    onAction: (MedicalFilesAction) -> Unit
) {
    val large = currentWindowLayout().isExpanded

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = title,
            showGoBackButton = true,
            onGoBackClicked = { onAction(MedicalFilesAction.OnGoBackClicked) }
        )
        if (!state.isConnected) {
            NoConnectionBanner(modifier = Modifier.fillMaxSize())
            return@Column
        }
        Row(
            modifier = Modifier
                .padding(horizontal = if (large) 24.dp else 12.dp, vertical = 10.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            DefaultTextField(
                modifier = Modifier.weight(1f),
                leadingIcon = painterResource(UiRes.drawable.search_24px),
                leadingIconDescr = "",
                onValueChange = { onAction(MedicalFilesAction.OnSearchTextChanged(it)) },
                value = state.filter.search,
                placeholder = stringResource(UiRes.string.search_files)
            )
            Spacer(Modifier.width(8.dp))
            DefaultFilterButton(
                isActive = state.filter.isActive,
                onClick = { onAction(MedicalFilesAction.OnFiltersClicked) }
            )
        }
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                !state.isLoading && state.files.isEmpty() -> DefaultEmptyState(
                    stringResource(
                        if (state.isFiltering) UiRes.string.my_files_no_results
                        else UiRes.string.my_files_empty
                    )
                )
                else -> LazyVerticalGrid(
                    columns = if (large) GridCells.Adaptive(minSize = 320.dp) else GridCells.Fixed(1),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = if (large) 24.dp else 12.dp,
                        end = if (large) 24.dp else 12.dp,
                        bottom = if (large) 24.dp else 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(if (large) 20.dp else 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(if (large) 20.dp else 10.dp)
                ) {
                    items(state.files, key = { it.id }) { file ->
                        MedicalFileCard(
                            file = file,
                            onClick = { onAction(MedicalFilesAction.OnFileClicked(file)) }
                        )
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
    if (state.showFilterSheet) {
        MedicalFilesFilterBottomSheet(
            filter = state.filterDraft,
            onDismiss = { onAction(MedicalFilesAction.OnDismissFilters) },
            onRecordTypeClicked = { onAction(MedicalFilesAction.OnRecordTypeClicked(it)) },
            onKindClicked = { onAction(MedicalFilesAction.OnKindClicked(it)) },
            onStatusClicked = { onAction(MedicalFilesAction.OnStatusClicked(it)) },
            onFromDateChanged = { onAction(MedicalFilesAction.OnFromDateChanged(it)) },
            onToDateChanged = { onAction(MedicalFilesAction.OnToDateChanged(it)) },
            onSortDirectionChanged = { onAction(MedicalFilesAction.OnSortDirectionChanged(it)) },
            onClearClicked = { onAction(MedicalFilesAction.OnClearFiltersClicked) },
            onApplyClicked = { onAction(MedicalFilesAction.OnApplyFiltersClicked) }
        )
    }
}

@Preview
@Composable
private fun MedicalFilesScreenPreview() {
    AppTheme {
        MedicalFilesScreenRoot(
            title = stringResource(UiRes.string.my_files),
            state = MedicalFilesState(
                files = listOf(
                    PatientAttachment(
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
                    PatientAttachment(
                        id = "2",
                        originalFilename = "xray.png",
                        contentType = "image/png",
                        kind = AttachmentKind.IMAGE,
                        sizeBytes = 1_840_000,
                        status = AttachmentStatus.INFECTED,
                        createdAt = Instant.parse("2026-10-02T14:10:00Z"),
                        recordId = "r2",
                        recordTitle = "Chest X-ray",
                        recordType = MedicalRecordType.PROCEDURE,
                        recordCreatedAt = Instant.parse("2026-10-02T14:10:00Z"),
                        doctorId = "d2",
                        doctorName = "John Smith"
                    )
                )
            ),
            onAction = {}
        )
    }
}
