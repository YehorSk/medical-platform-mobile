package com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_patient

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
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultFilterButton
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultErrorState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultPagingFooter
import com.yehorsk.medical_platform_mobile.core.ui.components.other.NoConnectionBanner
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultTextField
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.MyPatientSummary
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_patient.component.PatientCard
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_patient.component.PatientFilterBottomSheet
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_patient.viewmodel.FindPatientAction
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_patient.viewmodel.FindPatientState
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_patient.viewmodel.FindPatientViewModel
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.my_patients
import medicalplatformmobile.shared.generated.resources.my_patients_empty
import medicalplatformmobile.shared.generated.resources.my_patients_no_results
import medicalplatformmobile.shared.generated.resources.search_24px
import medicalplatformmobile.shared.generated.resources.search_patients
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun FindPatientScreen(
    modifier: Modifier = Modifier,
    viewModel: FindPatientViewModel = koinViewModel(),
    goBack: () -> Unit,
    onPatientClicked: (String) -> Unit
){
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val patients = viewModel.patients.collectAsLazyPagingItems()

    FindPatientScreenRoot(
        modifier = modifier,
        state = state,
        patients = patients,
        goBack = goBack,
        onAction = { action ->
            when(action){
                is FindPatientAction.OnPatientClicked -> onPatientClicked(action.id)
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun FindPatientScreenRoot(
    modifier: Modifier = Modifier,
    state: FindPatientState,
    patients: LazyPagingItems<MyPatientSummary>,
    onAction: (FindPatientAction) -> Unit,
    goBack: () -> Unit
){
    val large = currentWindowLayout().isExpanded
    val refreshState = patients.loadState.refresh

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.my_patients),
            showGoBackButton = true,
            onGoBackClicked = { goBack() }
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
                onValueChange = { onAction(FindPatientAction.OnSearchTextChanged(it)) },
                value = state.filter.search,
                placeholder = stringResource(UiRes.string.search_patients)
            )
            Spacer(Modifier.width(8.dp))
            DefaultFilterButton(
                isActive = state.filter.isActive,
                onClick = { onAction(FindPatientAction.OnFiltersClicked) }
            )
        }
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                refreshState is LoadState.Error -> DefaultErrorState(
                    text = refreshState.error.toUiText().asString(),
                    onRetry = patients::retry
                )
                refreshState is LoadState.NotLoading && patients.itemCount == 0 -> DefaultEmptyState(
                    stringResource(
                        if (state.isFiltering) UiRes.string.my_patients_no_results
                        else UiRes.string.my_patients_empty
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
                    items(
                        count = patients.itemCount,
                        key = patients.itemKey { it.relationId }
                    ) { index ->
                        patients[index]?.let { patient ->
                            PatientCard(
                                patient = patient,
                                onClick = { onAction(FindPatientAction.OnPatientClicked(patient.patientId)) }
                            )
                        }
                    }
                    if (patients.loadState.append !is LoadState.NotLoading) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            DefaultPagingFooter(
                                loadState = patients.loadState.append,
                                onRetry = patients::retry
                            )
                        }
                    }
                }
            }
            if (refreshState is LoadState.Loading) {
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
        PatientFilterBottomSheet(
            filter = state.filterDraft,
            onDismiss = { onAction(FindPatientAction.OnDismissFilters) },
            onGenderClicked = { onAction(FindPatientAction.OnGenderClicked(it)) },
            onBloodTypeClicked = { onAction(FindPatientAction.OnBloodTypeClicked(it)) },
            onBornFromChanged = { onAction(FindPatientAction.OnBornFromChanged(it)) },
            onBornToChanged = { onAction(FindPatientAction.OnBornToChanged(it)) },
            onSortDirectionChanged = { onAction(FindPatientAction.OnSortDirectionChanged(it)) },
            onClearClicked = { onAction(FindPatientAction.OnClearFiltersClicked) },
            onApplyClicked = { onAction(FindPatientAction.OnApplyFiltersClicked) }
        )
    }
}
