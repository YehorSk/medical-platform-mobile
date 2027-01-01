package com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Badge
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
import androidx.paging.LoadState
import com.yehorsk.medical_platform_mobile.core.domain.push.PushTarget
import com.yehorsk.medical_platform_mobile.core.ui.components.cards.DefaultActivityCard
import com.yehorsk.medical_platform_mobile.core.ui.components.layouts.AppTopBar
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultEmptyState
import com.yehorsk.medical_platform_mobile.core.ui.components.other.DefaultPagingFooter
import com.yehorsk.medical_platform_mobile.core.util.ObserveAsEvents
import com.yehorsk.medical_platform_mobile.core.util.currentWindowLayout
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.Notification
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.NotificationType
import com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.util.icon
import com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.util.text
import com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.util.title
import com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.viewmodel.NotificationsAction
import com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.viewmodel.NotificationsEvent
import com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.viewmodel.NotificationsState
import com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.viewmodel.NotificationsViewModel
import com.yehorsk.medical_platform_mobile.util.toLocalShortDisplay
import com.yehorsk.theme.AppTheme
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.notification_new
import medicalplatformmobile.shared.generated.resources.notifications
import medicalplatformmobile.shared.generated.resources.notifications_empty
import medicalplatformmobile.shared.generated.resources.notifications_mark_all_read
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import kotlin.time.Instant

@Composable
fun NotificationsScreen(
    modifier: Modifier = Modifier,
    viewModel: NotificationsViewModel = koinViewModel(),
    onGoBackClicked: () -> Unit,
    navigateTo: (PushTarget) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ObserveAsEvents(viewModel.events) { event ->
        when (event) {
            is NotificationsEvent.OpenTarget -> navigateTo(event.target)
        }
    }

    NotificationsScreenRoot(
        modifier = modifier,
        state = state,
        onAction = { action ->
            when (action) {
                NotificationsAction.OnGoBackClicked -> onGoBackClicked()
                else -> viewModel.onAction(action)
            }
        }
    )
}

@Composable
fun NotificationsScreenRoot(
    modifier: Modifier = Modifier,
    state: NotificationsState,
    onAction: (NotificationsAction) -> Unit
) {
    val columns = if (currentWindowLayout().isExpanded) 2 else 1

    Column(modifier = modifier.fillMaxSize()) {
        AppTopBar(
            title = stringResource(UiRes.string.notifications),
            showGoBackButton = true,
            onGoBackClicked = { onAction(NotificationsAction.OnGoBackClicked) },
            actions = {
                if (state.notifications.any { !it.isRead }) {
                    TextButton(onClick = { onAction(NotificationsAction.OnMarkAllReadClick) }) {
                        Text(
                            text = stringResource(UiRes.string.notifications_mark_all_read),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        )
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                state.isLoading && state.notifications.isEmpty() -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                state.notifications.isEmpty() ->
                    DefaultEmptyState(stringResource(UiRes.string.notifications_empty))
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(state.notifications, key = { it.id }) { notification ->
                        DefaultActivityCard(
                            icon = notification.type.icon(),
                            title = notification.type.title(),
                            details = listOfNotNull(notification.type.text()),
                            detailsMaxLines = 3,
                            timestamp = notification.createdAt.toLocalShortDisplay(),
                            onClick = { onAction(NotificationsAction.OnNotificationClick(notification)) },
                            badges = {
                                if (!notification.isRead) {
                                    Badge { Text(stringResource(UiRes.string.notification_new)) }
                                }
                            }
                        )
                    }
                    if (state.hasOlder) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            LaunchedEffect(state.olderLoadState) {
                                if (state.olderLoadState is LoadState.NotLoading) onAction(NotificationsAction.OnLoadOlder)
                            }
                            DefaultPagingFooter(
                                loadState = state.olderLoadState,
                                onRetry = { onAction(NotificationsAction.OnLoadOlder) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun NotificationsScreenPreview() {
    AppTheme {
        NotificationsScreenRoot(
            state = NotificationsState(
                isLoading = false,
                notifications = listOf(
                    Notification(
                        id = "1",
                        type = NotificationType.NEW_MESSAGE,
                        referenceId = "c1",
                        createdAt = Instant.parse("2026-11-28T18:20:00Z"),
                        isRead = false
                    ),
                    Notification(
                        id = "2",
                        type = NotificationType.APPOINTMENT_CONFIRMED,
                        referenceId = "a1",
                        createdAt = Instant.parse("2026-11-27T09:05:00Z"),
                        isRead = true
                    )
                )
            ),
            onAction = {}
        )
    }
}
