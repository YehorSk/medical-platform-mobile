package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.DestructiveConfirmationDialog
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.rememberDiscardChangesGuard
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.DefaultTwoPaneLayout
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultErrorState
import com.yehorsk.medical_platform_mobile.core.util.ObserveAsEvents
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordLimits
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.AnatomyPane
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.RecordFormFields
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.RecordTextFormField
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectMedicalRecordViewModel
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectRecordAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectRecordEvent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectRecordForm
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel.CorrectRecordState
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.anatomy_tab
import medicalplatformmobile.shared.generated.resources.details_tab
import medicalplatformmobile.shared.generated.resources.record_conflict_description
import medicalplatformmobile.shared.generated.resources.record_conflict_keep
import medicalplatformmobile.shared.generated.resources.record_conflict_load
import medicalplatformmobile.shared.generated.resources.record_conflict_title
import medicalplatformmobile.shared.generated.resources.record_correct_reason
import medicalplatformmobile.shared.generated.resources.record_correct_save
import medicalplatformmobile.shared.generated.resources.record_correct_title
import medicalplatformmobile.shared.generated.resources.record_reason_placeholder
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun CorrectMedicalRecordScreen(
    modifier: Modifier = Modifier,
    viewModel: CorrectMedicalRecordViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
    onRecordCorrected: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val leave = rememberDiscardChangesGuard(
        hasUnsavedChanges = state.hasUnsavedChanges,
        isSaving = state.isSubmitting,
        onLeave = onGoBackClicked
    )

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            CorrectRecordEvent.RecordCorrected -> onRecordCorrected()
        }
    }

    CorrectMedicalRecordScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                CorrectRecordAction.OnGoBackClicked -> leave()
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun CorrectMedicalRecordScreenRoot(
    modifier: Modifier = Modifier,
    state: CorrectRecordState,
    onAction: (CorrectRecordAction) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.record_correct_title),
            showGoBackButton = true,
            onGoBackClicked = { onAction(CorrectRecordAction.OnGoBackClicked) }
        )
        Box(modifier = Modifier.fillMaxSize()) {
            val form = state.form
            when {
                form != null -> DefaultTwoPaneLayout(
                    firstLabel = stringResource(UiRes.string.details_tab),
                    secondLabel = stringResource(UiRes.string.anatomy_tab),
                    showSecondPane = state.showAnatomy,
                    onShowSecondPaneChanged = { onAction(CorrectRecordAction.OnShowAnatomyChanged(it)) },
                    firstPane = { CorrectionPane(form = form, state = state, onAction = onAction) },
                    secondPane = {
                        AnatomyPane(
                            gender = state.patientGender,
                            selectedRegion = state.selectedRegion,
                            selectedParts = form.bodyParts,
                            onBodyPartToggled = { onAction(CorrectRecordAction.OnBodyPartSelected(it)) },
                            onRegionToggled = { onAction(CorrectRecordAction.OnRegionSelected(it)) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )
                state.loadError != null -> DefaultErrorState(
                    text = state.loadError.asString(),
                    onRetry = { onAction(CorrectRecordAction.OnRetryClicked) }
                )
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
    if (state.showConflictDialog) {
        DestructiveConfirmationDialog(
            title = stringResource(UiRes.string.record_conflict_title),
            description = stringResource(UiRes.string.record_conflict_description),
            confirmButtonText = stringResource(UiRes.string.record_conflict_load),
            cancelButtonText = stringResource(UiRes.string.record_conflict_keep),
            onConfirmClick = { onAction(CorrectRecordAction.OnLoadLatestClicked) },
            onCancelClick = { onAction(CorrectRecordAction.OnKeepTextClicked) },
            onDismiss = { onAction(CorrectRecordAction.OnKeepTextClicked) }
        )
    }
}

@Composable
private fun CorrectionPane(
    form: CorrectRecordForm,
    state: CorrectRecordState,
    onAction: (CorrectRecordAction) -> Unit
) {
    val canSubmit = !state.isSubmitting && !state.isLoading
    val onSubmit = { if (canSubmit) onAction(CorrectRecordAction.OnSaveClicked) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        RecordFormFields(
            type = form.type,
            title = form.title,
            diagnosis = form.diagnosis,
            description = form.description,
            recommendations = form.recommendations,
            onTypeSelected = { onAction(CorrectRecordAction.OnTypeSelected(it)) },
            onTitleChanged = { onAction(CorrectRecordAction.OnTitleChanged(it)) },
            onDiagnosisChanged = { onAction(CorrectRecordAction.OnDiagnosisChanged(it)) },
            onDescriptionChanged = { onAction(CorrectRecordAction.OnDescriptionChanged(it)) },
            onRecommendationsChanged = { onAction(CorrectRecordAction.OnRecommendationsChanged(it)) }
        )
        RecordTextFormField(
            label = UiRes.string.record_correct_reason,
            placeholder = UiRes.string.record_reason_placeholder,
            value = state.reason,
            limit = MedicalRecordLimits.REASON,
            onValueChange = { onAction(CorrectRecordAction.OnReasonChanged(it)) },
            imeAction = ImeAction.Done,
            onImeAction = onSubmit
        )
        DefaultButton(
            modifier = Modifier.padding(vertical = 12.dp),
            text = stringResource(UiRes.string.record_correct_save),
            loading = state.isSubmitting,
            enabled = canSubmit,
            onClick = onSubmit
        )
    }
}

@Preview
@Composable
private fun CorrectMedicalRecordScreenPreview() {
    AppTheme {
        CorrectMedicalRecordScreenRoot(
            state = CorrectRecordState(
                isLoading = false,
                form = CorrectRecordForm(
                    version = 1,
                    type = MedicalRecordType.DIAGNOSIS,
                    title = "Knee pain",
                    diagnosis = "Sprain",
                    description = "Pain after running",
                    recommendations = "Rest for two weeks",
                    bodyParts = emptyList()
                ),
                reason = "Wrong knee"
            ),
            onAction = {}
        )
    }
}
