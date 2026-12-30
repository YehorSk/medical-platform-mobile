package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details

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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.DestructiveConfirmationDialog
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.DefaultTwoPaneLayout
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.NoConnectionBanner
import com.yehorsk.medical_platform_mobile.core.ui.components.textfields.DefaultMultilineTextField
import com.yehorsk.medical_platform_mobile.core.util.ObserveAsEvents
import com.yehorsk.medical_platform_mobile.feature.appointments.domain.model.Gender
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentStatus
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyPartSelection
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordAttachment
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyPart
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordLimits
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.AnatomyPane
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.tooLongError
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.component.RecordDetailsPane
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsEvent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel.MedicalRecordDetailsViewModel
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.anatomy_tab
import medicalplatformmobile.shared.generated.resources.cancel_btn
import medicalplatformmobile.shared.generated.resources.details_tab
import medicalplatformmobile.shared.generated.resources.medical_record
import medicalplatformmobile.shared.generated.resources.record_mark_error_confirm
import medicalplatformmobile.shared.generated.resources.record_mark_error_description
import medicalplatformmobile.shared.generated.resources.record_mark_error_title
import medicalplatformmobile.shared.generated.resources.record_not_found
import medicalplatformmobile.shared.generated.resources.record_reason_placeholder
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun MedicalRecordDetailsScreen(
    modifier: Modifier = Modifier,
    viewModel: MedicalRecordDetailsViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
    onOpenAttachment: (recordId: String, attachment: MedicalRecordAttachment) -> Unit,
    onHistoryClicked: (recordId: String, patientGender: Gender) -> Unit,
    onCorrectClicked: (recordId: String, patientGender: Gender) -> Unit = { _, _ -> },
    onRecordChanged: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            MedicalRecordDetailsEvent.RecordChanged -> onRecordChanged()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_START) {
        viewModel.onAction(MedicalRecordDetailsAction.OnScreenStarted)
    }

    MedicalRecordDetailsScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                MedicalRecordDetailsAction.OnGoBackClicked -> onGoBackClicked()
                MedicalRecordDetailsAction.OnHistoryClicked ->
                    state.record?.let { onHistoryClicked(it.id, state.patientGender) }
                MedicalRecordDetailsAction.OnCorrectClicked ->
                    state.record?.let { onCorrectClicked(it.id, state.patientGender) }
                is MedicalRecordDetailsAction.OnAttachmentClicked -> {
                    val record = state.record
                    if (record != null && action.attachment.status == AttachmentStatus.AVAILABLE) {
                        onOpenAttachment(record.id, action.attachment)
                    }
                }
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun MedicalRecordDetailsScreenRoot(
    modifier: Modifier = Modifier,
    state: MedicalRecordDetailsState,
    onAction: (MedicalRecordDetailsAction) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.medical_record),
            showGoBackButton = true,
            onGoBackClicked = { onAction(MedicalRecordDetailsAction.OnGoBackClicked) }
        )
        if (!state.isConnected) {
            NoConnectionBanner(modifier = Modifier.fillMaxSize())
            return@Column
        }
        Box(modifier = Modifier.fillMaxSize()) {
            val record = state.record
            when {
                record != null -> DefaultTwoPaneLayout(
                    firstLabel = stringResource(UiRes.string.details_tab),
                    secondLabel = stringResource(UiRes.string.anatomy_tab),
                    showSecondPane = state.showAnatomy,
                    onShowSecondPaneChanged = { onAction(MedicalRecordDetailsAction.OnShowAnatomyChanged(it)) },
                    firstPane = {
                        RecordDetailsPane(
                            record = record,
                            canChange = state.canChange,
                            canExport = state.canExport,
                            hasHistory = state.hasHistory,
                            isRequestingExport = state.isRequestingExport,
                            onAction = onAction
                        )
                    },
                    secondPane = {
                        AnatomyPane(
                            gender = state.patientGender,
                            selectedRegion = state.selectedRegion,
                            selectedParts = state.highlightedParts,
                            onBodyPartToggled = {},
                            onRegionToggled = { onAction(MedicalRecordDetailsAction.OnRegionSelected(it)) },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                )
                !state.isLoading -> DefaultEmptyState(stringResource(UiRes.string.record_not_found))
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
    if (state.showMarkErrorDialog) {
        DestructiveConfirmationDialog(
            title = stringResource(UiRes.string.record_mark_error_title),
            description = stringResource(UiRes.string.record_mark_error_description),
            confirmButtonText = stringResource(UiRes.string.record_mark_error_confirm),
            isConfirmLoading = state.isMarkingError,
            isConfirmEnabled = state.canMarkError,
            cancelButtonText = stringResource(UiRes.string.cancel_btn),
            onConfirmClick = { onAction(MedicalRecordDetailsAction.OnMarkErrorConfirmed) },
            onCancelClick = { onAction(MedicalRecordDetailsAction.OnMarkErrorDismissed) },
            onDismiss = { onAction(MedicalRecordDetailsAction.OnMarkErrorDismissed) }
        ) {
            DefaultMultilineTextField(
                value = state.errorReason,
                minLines = 3,
                placeholder = stringResource(UiRes.string.record_reason_placeholder),
                enabled = !state.isMarkingError,
                error = tooLongError(state.errorReason, MedicalRecordLimits.REASON),
                onValueChange = { onAction(MedicalRecordDetailsAction.OnErrorReasonChanged(it)) }
            )
        }
    }
}

@Preview
@Composable
private fun MedicalRecordDetailsScreenPreview() {
    AppTheme {
        MedicalRecordDetailsScreenRoot(
            state = MedicalRecordDetailsState(
                isLoading = false,
                record = MedicalRecordDetails(
                    id = "1",
                    title = "Knee pain",
                    type = MedicalRecordType.DIAGNOSIS,
                    diagnosis = "Sprain",
                    description = "Pain after running",
                    recommendations = "Rest for two weeks",
                    bodyParts = listOf(BodyPartSelection(BodyPart.LEFT_KNEE, BodyRegion.FRONT)),
                    doctorId = "d1",
                    doctorName = "Anna Novak",
                    appointmentId = null,
                    createdAt = Instant.parse("2026-11-18T09:30:00Z"),
                    attachments = emptyList()
                )
            ),
            onAction = {}
        )
    }
}
