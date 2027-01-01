package com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.viewmodel

import androidx.paging.LoadState
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.Notification

data class NotificationsState(
    val notifications: List<Notification> = emptyList(),
    val isLoading: Boolean = true,
    val hasOlder: Boolean = false,
    val olderLoadState: LoadState = LoadState.NotLoading(false)
)
