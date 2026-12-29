package com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultButton
import com.yehorsk.medical_platform_mobile.core.ui.components.buttons.DefaultRefreshButton
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultActivityCard
import com.yehorsk.medical_platform_mobile.core.ui.components.dialogs.DestructiveConfirmationDialog
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultErrorState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultStatusBadge
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.settings.domain.model.DeviceSession
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.viewmodel.DevicesAction
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.viewmodel.DevicesState
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.viewmodel.DevicesViewModel
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.viewmodel.EndSessionTarget
import com.yehorsk.medical_platform_mobile.util.toLocalShortDisplay
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.cancel_btn
import medicalplatformmobile.shared.generated.resources.devices_24px
import medicalplatformmobile.shared.generated.resources.your_devices
import medicalplatformmobile.shared.generated.resources.your_devices_hint
import medicalplatformmobile.shared.generated.resources.device_unknown
import medicalplatformmobile.shared.generated.resources.device_current
import medicalplatformmobile.shared.generated.resources.device_signed_in
import medicalplatformmobile.shared.generated.resources.device_last_active
import medicalplatformmobile.shared.generated.resources.device_new
import medicalplatformmobile.shared.generated.resources.device_end_session
import medicalplatformmobile.shared.generated.resources.device_end_others
import medicalplatformmobile.shared.generated.resources.device_end_title
import medicalplatformmobile.shared.generated.resources.device_end_description
import medicalplatformmobile.shared.generated.resources.device_end_others_title
import medicalplatformmobile.shared.generated.resources.device_end_others_description
import medicalplatformmobile.shared.generated.resources.device_end_confirm
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun DevicesScreen(
    modifier: Modifier = Modifier,
    newSessionId: String? = null,
    viewModel: DevicesViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(newSessionId) {
        newSessionId?.let { viewModel.onAction(DevicesAction.OnNewSessionOpened(it)) }
    }

    DevicesScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                DevicesAction.OnGoBackClicked -> onGoBackClicked()
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun DevicesScreenRoot(
    modifier: Modifier = Modifier,
    state: DevicesState,
    onAction: (DevicesAction) -> Unit
) {
    val columns = if (currentWindowLayout().isExpanded) 2 else 1

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.your_devices),
            showGoBackButton = true,
            onGoBackClicked = { onAction(DevicesAction.OnGoBackClicked) },
            actions = {
                DefaultRefreshButton(
                    modifier = Modifier.size(30.dp),
                    enabled = !state.isLoading,
                    onClick = { onAction(DevicesAction.OnRetryClicked) }
                )
            }
        )
        Box(modifier = Modifier.fillMaxSize()) {
            if (state.error != null) {
                DefaultErrorState(
                    text = state.error.asString(),
                    onRetry = { onAction(DevicesAction.OnRetryClicked) }
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = stringResource(UiRes.string.your_devices_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                    items(state.sessions, key = { it.id }) { session ->
                        DeviceSessionCard(
                            session = session,
                            isNew = session.id == state.newSessionId,
                            onEndClick = { onAction(DevicesAction.OnEndSessionClicked(session)) }
                        )
                    }
                    if (state.hasOtherSessions) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            DefaultButton(
                                text = stringResource(UiRes.string.device_end_others),
                                color = MaterialTheme.colorScheme.error,
                                textColor = MaterialTheme.colorScheme.onError,
                                onClick = { onAction(DevicesAction.OnEndOthersClicked) }
                            )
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

    state.confirmation?.let { target ->
        EndSessionDialog(
            target = target,
            isEnding = state.isEnding,
            onAction = onAction
        )
    }
}

@Composable
private fun DeviceSessionCard(
    session: DeviceSession,
    isNew: Boolean,
    onEndClick: () -> Unit
) {
    DefaultActivityCard(
        icon = painterResource(UiRes.drawable.devices_24px),
        title = session.displayName(),
        details = listOfNotNull(
            session.signedInAt?.let { stringResource(UiRes.string.device_signed_in, it.toLocalShortDisplay()) },
            session.lastActiveAt?.let { stringResource(UiRes.string.device_last_active, it.toLocalShortDisplay()) }
        ),
        footer = {
            if (!session.isCurrent) {
                TextButton(onClick = onEndClick) {
                    Text(
                        text = stringResource(UiRes.string.device_end_session),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        badges = {
            if (session.isCurrent) DefaultStatusBadge(text = stringResource(UiRes.string.device_current))
            if (isNew) DefaultStatusBadge(text = stringResource(UiRes.string.device_new))
        }
    )
}

@Composable
private fun EndSessionDialog(
    target: EndSessionTarget,
    isEnding: Boolean,
    onAction: (DevicesAction) -> Unit
) {
    val title = when (target) {
        is EndSessionTarget.One -> stringResource(UiRes.string.device_end_title)
        EndSessionTarget.Others -> stringResource(UiRes.string.device_end_others_title)
    }
    val description = when (target) {
        is EndSessionTarget.One ->
            stringResource(UiRes.string.device_end_description, target.session.displayName())
        EndSessionTarget.Others -> stringResource(UiRes.string.device_end_others_description)
    }
    DestructiveConfirmationDialog(
        title = title,
        description = description,
        confirmButtonText = stringResource(UiRes.string.device_end_confirm),
        cancelButtonText = stringResource(UiRes.string.cancel_btn),
        isConfirmLoading = isEnding,
        isConfirmEnabled = !isEnding,
        onConfirmClick = { onAction(DevicesAction.OnConfirmClicked) },
        onCancelClick = { onAction(DevicesAction.OnDismissConfirmation) },
        onDismiss = { onAction(DevicesAction.OnDismissConfirmation) }
    )
}

@Composable
private fun DeviceSession.displayName(): String =
    deviceName ?: stringResource(UiRes.string.device_unknown)

@Preview
@Composable
private fun DevicesScreenPreview() {
    AppTheme {
        DevicesScreenRoot(
            state = DevicesState(
                sessions = listOf(
                    DeviceSession(
                        id = "1",
                        deviceName = "Google Pixel 8",
                        signedInAt = Instant.parse("2026-12-20T09:12:00Z"),
                        lastActiveAt = Instant.parse("2026-12-29T08:40:00Z"),
                        isCurrent = true
                    ),
                    DeviceSession(
                        id = "2",
                        deviceName = null,
                        signedInAt = Instant.parse("2026-12-02T17:30:00Z"),
                        lastActiveAt = Instant.parse("2026-12-11T20:05:00Z"),
                        isCurrent = false
                    )
                )
            ),
            onAction = {}
        )
    }
}
