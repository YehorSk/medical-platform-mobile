package com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.feature.notifications.data.mappers.toPushTarget
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationRepository
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.Notification
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationsViewModel(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsState())
    val uiState = _uiState.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = NotificationsState()
    )

    private val eventChannel = Channel<NotificationsEvent>()
    val events = eventChannel.receiveAsFlow()

    init {
        notificationRepository
            .observeNotifications()
            .onEach { notifications -> _uiState.update { it.copy(notifications = notifications) } }
            .launchIn(viewModelScope)
        refresh()
    }

    fun onAction(action: NotificationsAction) {
        when (action) {
            is NotificationsAction.OnNotificationClick -> onNotificationClick(action.notification)
            NotificationsAction.OnMarkAllReadClick -> markAllAsRead()
            NotificationsAction.OnGoBackClicked -> {}
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            notificationRepository
                .refresh()
                .onFailure { error -> SnackbarController.sendEvent(SnackbarEvent(error = error)) }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun markAllAsRead() {
        viewModelScope.launch {
            notificationRepository
                .markAllAsRead()
                .onFailure { error -> SnackbarController.sendEvent(SnackbarEvent(error = error)) }
        }
    }

    private fun onNotificationClick(notification: Notification) {
        viewModelScope.launch {
            if (!notification.isRead) {
                notificationRepository
                    .markAsRead(notification.id)
                    .onFailure { error -> SnackbarController.sendEvent(SnackbarEvent(error = error)) }
            }
            notification.toPushTarget()?.let { eventChannel.send(NotificationsEvent.OpenTarget(it)) }
        }
    }
}
