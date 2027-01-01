package com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.LoadState
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.DataErrorException
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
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

    private var nextPage = 1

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
            NotificationsAction.OnLoadOlder -> loadOlder()
            NotificationsAction.OnGoBackClicked -> {}
        }
    }

    private fun refresh() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            notificationRepository
                .loadPage(0)
                .onSuccess { hasOlder -> _uiState.update { it.copy(hasOlder = hasOlder) } }
                .onFailure { error -> SnackbarController.sendEvent(SnackbarEvent(error = error)) }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun loadOlder() {
        val state = _uiState.value
        if (!state.hasOlder || state.olderLoadState is LoadState.Loading) return
        viewModelScope.launch {
            _uiState.update { it.copy(olderLoadState = LoadState.Loading) }
            notificationRepository
                .loadPage(nextPage)
                .onSuccess { hasOlder ->
                    nextPage++
                    _uiState.update { it.copy(hasOlder = hasOlder, olderLoadState = LoadState.NotLoading(false)) }
                }
                .onFailure { error ->
                    val remoteError = error as? DataError.Remote ?: DataError.Remote.Status.UNKNOWN
                    _uiState.update { it.copy(olderLoadState = LoadState.Error(DataErrorException(remoteError))) }
                }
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
