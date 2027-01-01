package com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.viewmodel

import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.Notification

sealed interface NotificationsAction {
    data object OnGoBackClicked : NotificationsAction
    data object OnMarkAllReadClick : NotificationsAction
    data object OnLoadOlder : NotificationsAction
    data class OnNotificationClick(val notification: Notification) : NotificationsAction
}
