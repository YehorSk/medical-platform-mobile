package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_version

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultNoticeCard
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.DefaultTwoPaneLayout
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultErrorState
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordType
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordVersion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordVersionDetails
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.AnatomyPane
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.RecordContent
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_version.viewmodel.RecordVersionAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_version.viewmodel.RecordVersionState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_version.viewmodel.RecordVersionViewModel
import com.yehorsk.medical_platform_mobile.util.toLocalShortDisplay
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.anatomy_tab
import medicalplatformmobile.shared.generated.resources.details_tab
import medicalplatformmobile.shared.generated.resources.medical_record
import medicalplatformmobile.shared.generated.resources.record_created_at
import medicalplatformmobile.shared.generated.resources.record_reason
import medicalplatformmobile.shared.generated.resources.record_version_current
import medicalplatformmobile.shared.generated.resources.record_version_number
import medicalplatformmobile.shared.generated.resources.record_version_old
import medicalplatformmobile.shared.generated.resources.record_version_old_text
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun RecordVersionScreen(
    modifier: Modifier = Modifier,
    viewModel: RecordVersionViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    RecordVersionScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                RecordVersionAction.OnGoBackClicked -> onGoBackClicked()
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun RecordVersionScreenRoot(
    modifier: Modifier = Modifier,
    state: RecordVersionState,
    onAction: (RecordVersionAction) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = state.details?.let { stringResource(UiRes.string.record_version_number, it.version.number) }
                ?: stringResource(UiRes.string.medical_record),
            showGoBackButton = true,
            onGoBackClicked = { onAction(RecordVersionAction.OnGoBackClicked) }
        )
        val details = state.details
        when {
            state.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            details != null -> DefaultTwoPaneLayout(
                firstLabel = stringResource(UiRes.string.details_tab),
                secondLabel = stringResource(UiRes.string.anatomy_tab),
                showSecondPane = state.showAnatomy,
                onShowSecondPaneChanged = { onAction(RecordVersionAction.OnShowAnatomyChanged(it)) },
                firstPane = { VersionPane(details) },
                secondPane = {
                    AnatomyPane(
                        gender = state.patientGender,
                        selectedRegion = state.selectedRegion,
                        selectedParts = state.highlightedParts,
                        onBodyPartToggled = {},
                        onRegionToggled = { onAction(RecordVersionAction.OnRegionSelected(it)) },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            )
            state.error != null -> DefaultErrorState(
                text = state.error.asString(),
                onRetry = { onAction(RecordVersionAction.OnRetryClicked) }
            )
        }
    }
}

@Composable
private fun VersionPane(details: MedicalRecordVersionDetails) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (details.version.isCurrent) {
            DefaultNoticeCard(title = stringResource(UiRes.string.record_version_current))
        } else {
            DefaultNoticeCard(
                title = stringResource(UiRes.string.record_version_old),
                lines = listOf(stringResource(UiRes.string.record_version_old_text)),
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
        }
        RecordContent(
            title = details.title,
            type = details.type,
            doctorName = details.version.doctorName,
            details = listOfNotNull(
                details.version.createdAt?.let {
                    stringResource(UiRes.string.record_created_at, it.toLocalShortDisplay())
                },
                details.version.reason?.let { stringResource(UiRes.string.record_reason, it) }
            ),
            diagnosis = details.diagnosis,
            description = details.description,
            recommendations = details.recommendations
        )
    }
}

@Preview
@Composable
private fun RecordVersionScreenPreview() {
    AppTheme {
        RecordVersionScreenRoot(
            state = RecordVersionState(
                isLoading = false,
                details = MedicalRecordVersionDetails(
                    version = MedicalRecordVersion(
                        number = 1,
                        isCurrent = false,
                        createdAt = Instant.parse("2026-11-18T09:30:00Z"),
                        doctorName = "Anna Novak",
                        reason = null
                    ),
                    title = "Knee pain",
                    type = MedicalRecordType.DIAGNOSIS,
                    diagnosis = "Sprain",
                    description = "Pain after running",
                    recommendations = "",
                    bodyParts = emptyList()
                )
            ),
            onAction = {}
        )
    }
}
