package com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_doctor

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import com.yehorsk.medical_platform_mobile.core.domain.model.DoctorSummary
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultFilterButton
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultErrorState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultPagingFooter
import com.yehorsk.medical_platform_mobile.core.ui.components.other.NoConnectionBanner
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultTextField
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_doctor.component.DoctorCard
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_doctor.component.DoctorFilterBottomSheet
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_doctor.viewmodel.FindDoctorAction
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_doctor.viewmodel.FindDoctorState
import com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_doctor.viewmodel.FindDoctorViewModel
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.find_a_doctor
import medicalplatformmobile.shared.generated.resources.my_doctors
import medicalplatformmobile.shared.generated.resources.search_24px
import medicalplatformmobile.shared.generated.resources.search_doctors
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

@Composable
fun FindDoctorScreen(
    modifier: Modifier = Modifier,
    viewModel: FindDoctorViewModel,
    goBack: () -> Unit,
    onDoctorClicked: (String) -> Unit
){

    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val doctors = viewModel.doctors.collectAsLazyPagingItems()

    FindDoctorScreenRoot(
        modifier = modifier,
        goBack = { goBack() },
        state = state,
        doctors = doctors,
        onAction = { action ->
            when(action){
                is FindDoctorAction.OnDoctorClicked -> onDoctorClicked(action.id)
                else -> viewModel.onAction(action)
            }
        }
    )

}

@Composable
fun FindDoctorScreenRoot(
    modifier: Modifier = Modifier,
    state: FindDoctorState,
    doctors: LazyPagingItems<DoctorSummary>,
    onAction: (FindDoctorAction) -> Unit,
    goBack: () -> Unit
){
    val refreshState = doctors.loadState.refresh

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(
                if (state.form.showMyDoctors) UiRes.string.my_doctors else UiRes.string.find_a_doctor
            ),
            showGoBackButton = true,
            onGoBackClicked = { goBack() }
        )
        Box(modifier = Modifier.fillMaxSize()) {
            if (!state.isConnected) {
                NoConnectionBanner(
                    modifier = Modifier.fillMaxSize()
                )
            }else{
                Column {
                    Row(
                        modifier = Modifier
                            .padding(10.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        // Top, because DefaultTextField reserves empty space below for error text
                        verticalAlignment = Alignment.Top
                    ) {
                        DefaultTextField(
                            modifier = Modifier.weight(1f),
                            leadingIcon = painterResource(UiRes.drawable.search_24px),
                            leadingIconDescr = "",
                            onValueChange = { onAction(FindDoctorAction.OnSearchTextChanged(it)) },
                            value = state.form.search,
                            placeholder = stringResource(UiRes.string.search_doctors)
                        )
                        Spacer(Modifier.width(8.dp))
                        DefaultFilterButton(
                            isActive = state.form.city.isNotBlank() || state.form.specializations.isNotEmpty(),
                            onClick = { onAction(FindDoctorAction.OnFiltersClicked) }
                        )
                    }
                    if (refreshState is LoadState.Error) {
                        DefaultErrorState(
                            text = refreshState.error.toUiText().asString(),
                            onRetry = doctors::retry
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(
                                count = doctors.itemCount,
                                key = doctors.itemKey { it.id }
                            ) { index ->
                                doctors[index]?.let { doctor ->
                                    DoctorCard(
                                        doctor = doctor,
                                        rating = 10f,
                                        reviewsCount = 10,
                                        onClick = { onAction(FindDoctorAction.OnDoctorClicked(doctor.id)) },
                                    )
                                }
                            }
                            if (doctors.loadState.append !is LoadState.NotLoading) {
                                item {
                                    DefaultPagingFooter(
                                        loadState = doctors.loadState.append,
                                        onRetry = doctors::retry
                                    )
                                }
                            }
                        }
                    }
                }
            }
            // Drawn last so it overlays the list
            if (state.isConnected && refreshState is LoadState.Loading) {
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
    if(state.showFilterBottomSheet){
        DoctorFilterBottomSheet(
            onDismiss = { onAction(FindDoctorAction.OnDismissFilters) },
            state = state,
            onSpecializationClicked = { onAction(FindDoctorAction.OnSpecializationClicked(it)) },
            onCityValueChanged = { onAction(FindDoctorAction.OnCityTextChanged(it)) },
            onApplyFiltersClicked = { onAction(FindDoctorAction.OnApplyFiltersClicked) },
        )
    }
}