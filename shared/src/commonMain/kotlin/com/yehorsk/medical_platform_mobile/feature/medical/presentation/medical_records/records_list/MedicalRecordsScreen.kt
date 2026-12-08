package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list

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
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordSummary
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.component.MedicalRecordCard
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.component.MedicalRecordFilterBottomSheet
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel.MedicalRecordsAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel.MedicalRecordsState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel.MedicalRecordsViewModel
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.medical_records
import medicalplatformmobile.shared.generated.resources.medical_records_empty
import medicalplatformmobile.shared.generated.resources.medical_records_no_results
import medicalplatformmobile.shared.generated.resources.search_24px
import medicalplatformmobile.shared.generated.resources.search_medical_records
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun MedicalRecordsScreen(
    modifier: Modifier = Modifier,
    viewModel: MedicalRecordsViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
    onRecordClicked: (String) -> Unit,
){
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    MedicalRecordsScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                MedicalRecordsAction.OnGoBackClicked -> onGoBackClicked()
                is MedicalRecordsAction.OnRecordClicked -> onRecordClicked(action.recordId)
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun MedicalRecordsScreenRoot(
    modifier: Modifier = Modifier,
    state: MedicalRecordsState,
    onAction: (MedicalRecordsAction) -> Unit
) {
    val large = currentWindowLayout().isExpanded

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.medical_records),
            showGoBackButton = true,
            onGoBackClicked = { onAction(MedicalRecordsAction.OnGoBackClicked) }
        )
        if (!state.isConnected) {
            NoConnectionBanner(modifier = Modifier.fillMaxSize())
            return@Column
        }
        Row(
            modifier = Modifier
                .padding(horizontal = if (large) 24.dp else 12.dp, vertical = 10.dp)
                .fillMaxWidth(),
            // Top, because DefaultTextField reserves empty space below for error text
            verticalAlignment = Alignment.Top
        ) {
            DefaultTextField(
                modifier = Modifier.weight(1f),
                leadingIcon = painterResource(UiRes.drawable.search_24px),
                leadingIconDescr = "",
                onValueChange = { onAction(MedicalRecordsAction.OnSearchTextChanged(it)) },
                value = state.filter.search,
                placeholder = stringResource(UiRes.string.search_medical_records)
            )
            Spacer(Modifier.width(8.dp))
            DefaultFilterButton(
                isActive = state.filter.isActive,
                onClick = { onAction(MedicalRecordsAction.OnFiltersClicked) }
            )
        }
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                !state.isLoading && state.records.isEmpty() -> DefaultEmptyState(
                    stringResource(
                        if (state.isFiltering) UiRes.string.medical_records_no_results
                        else UiRes.string.medical_records_empty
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
                    items(state.records, key = { it.id }) { record ->
                        MedicalRecordCard(
                            record = record,
                            onClick = { onAction(MedicalRecordsAction.OnRecordClicked(record.id)) }
                        )
                    }
                }
            }
            // Drawn last so it overlays the list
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
        MedicalRecordFilterBottomSheet(
            filter = state.filterDraft,
            onDismiss = { onAction(MedicalRecordsAction.OnDismissFilters) },
            onTypeClicked = { onAction(MedicalRecordsAction.OnTypeClicked(it)) },
            onFromDateChanged = { onAction(MedicalRecordsAction.OnFromDateChanged(it)) },
            onToDateChanged = { onAction(MedicalRecordsAction.OnToDateChanged(it)) },
            onHasAttachmentsToggled = { onAction(MedicalRecordsAction.OnHasAttachmentsToggled(it)) },
            onSortDirectionChanged = { onAction(MedicalRecordsAction.OnSortDirectionChanged(it)) },
            onClearClicked = { onAction(MedicalRecordsAction.OnClearFiltersClicked) },
            onApplyClicked = { onAction(MedicalRecordsAction.OnApplyFiltersClicked) }
        )
    }
}

@Preview
@Composable
private fun MedicalRecordsScreenPreview() {
    AppTheme {
        MedicalRecordsScreenRoot(
            state = MedicalRecordsState(
                records = listOf(
                    MedicalRecordSummary(
                        id = "1",
                        title = "Annual check-up",
                        type = MedicalRecordType.VISIT,
                        doctorId = "d1",
                        doctorName = "John Smith",
                        appointmentId = "a1",
                        createdAt = Instant.parse("2026-11-18T09:30:00Z"),
                        attachmentCount = 2
                    ),
                    MedicalRecordSummary(
                        id = "2",
                        title = "Blood test",
                        type = MedicalRecordType.LAB_RESULT,
                        doctorId = "d2",
                        doctorName = "Anna Novak",
                        appointmentId = null,
                        createdAt = Instant.parse("2026-10-02T14:10:00Z"),
                        attachmentCount = 0
                    )
                )
            ),
            onAction = {}
        )
    }
}
