package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultActivityCard
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultErrorState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultStatusBadge
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordVersion
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_history.viewmodel.RecordHistoryAction
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_history.viewmodel.RecordHistoryState
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_history.viewmodel.RecordHistoryViewModel
import com.yehorsk.medical_platform_mobile.util.toLocalShortDisplay
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.history_24px
import medicalplatformmobile.shared.generated.resources.record_history
import medicalplatformmobile.shared.generated.resources.record_reason
import medicalplatformmobile.shared.generated.resources.record_version_current
import medicalplatformmobile.shared.generated.resources.record_version_number
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun RecordHistoryScreen(
    modifier: Modifier = Modifier,
    viewModel: RecordHistoryViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
    onVersionClicked: (Int) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    RecordHistoryScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                RecordHistoryAction.OnGoBackClicked -> onGoBackClicked()
                is RecordHistoryAction.OnVersionClicked -> onVersionClicked(action.number)
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun RecordHistoryScreenRoot(
    modifier: Modifier = Modifier,
    state: RecordHistoryState,
    onAction: (RecordHistoryAction) -> Unit
) {
    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.record_history),
            showGoBackButton = true,
            onGoBackClicked = { onAction(RecordHistoryAction.OnGoBackClicked) }
        )
        when {
            state.isLoading -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.error != null -> DefaultErrorState(
                text = state.error.asString(),
                onRetry = { onAction(RecordHistoryAction.OnRetryClicked) }
            )
            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(items = state.versions, key = { it.number }) { version ->
                    VersionCard(
                        version = version,
                        onClick = { onAction(RecordHistoryAction.OnVersionClicked(version.number)) }
                    )
                }
            }
        }
    }
}

@Composable
private fun VersionCard(version: MedicalRecordVersion, onClick: () -> Unit) {
    DefaultActivityCard(
        icon = painterResource(UiRes.drawable.history_24px),
        title = stringResource(UiRes.string.record_version_number, version.number),
        details = listOfNotNull(
            version.doctorName,
            version.reason?.let { stringResource(UiRes.string.record_reason, it) }
        ),
        detailsMaxLines = 3,
        timestamp = version.createdAt?.toLocalShortDisplay(),
        onClick = onClick,
        footer = {
            if (version.isCurrent) DefaultStatusBadge(text = stringResource(UiRes.string.record_version_current))
        }
    )
}

@Preview
@Composable
private fun RecordHistoryScreenPreview() {
    AppTheme {
        RecordHistoryScreenRoot(
            state = RecordHistoryState(
                isLoading = false,
                versions = listOf(
                    MedicalRecordVersion(
                        number = 2,
                        isCurrent = true,
                        createdAt = Instant.parse("2026-11-20T12:00:00Z"),
                        doctorName = "Anna Novak",
                        reason = "Wrong knee"
                    ),
                    MedicalRecordVersion(
                        number = 1,
                        isCurrent = false,
                        createdAt = Instant.parse("2026-11-18T09:30:00Z"),
                        doctorName = "Anna Novak",
                        reason = null
                    )
                )
            ),
            onAction = {}
        )
    }
}
