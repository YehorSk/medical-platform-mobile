package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.component

import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.DefaultTwoPaneLayout
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.AnatomyPane
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.viewmodel.CreateRecordAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.viewmodel.CreateRecordScreenState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.create_medical_record.viewmodel.CreateRecordTab
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.anatomy_tab
import medicalplatformmobile.shared.generated.resources.details_tab
import org.jetbrains.compose.resources.stringResource

@Composable
fun CreateMedicalRecordScreenLayout(
    state: CreateRecordScreenState,
    onAction: (CreateRecordAction) -> Unit,
    modifier: Modifier = Modifier
) {
    DefaultTwoPaneLayout(
        modifier = modifier,
        firstLabel = stringResource(UiRes.string.details_tab),
        secondLabel = stringResource(UiRes.string.anatomy_tab),
        showSecondPane = state.currentTab == CreateRecordTab.ANATOMY,
        onShowSecondPaneChanged = { showAnatomy ->
            onAction(
                CreateRecordAction.OnTabSelected(
                    if (showAnatomy) CreateRecordTab.ANATOMY else CreateRecordTab.DETAILS
                )
            )
        },
        firstPane = { DetailsPane(state = state, onAction = onAction) },
        secondPane = {
            AnatomyPane(
                gender = state.appointment?.patient?.gender ?: Gender.UNKNOWN,
                selectedRegion = state.selectedRegion,
                selectedParts = state.form.selectedBodyParts,
                onBodyPartToggled = { onAction(CreateRecordAction.OnBodyPartSelected(it)) },
                onRegionToggled = { onAction(CreateRecordAction.OnBodyRegionSelected(it)) },
                modifier = Modifier.fillMaxSize()
            )
        }
    )
}
