package com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.push.PushTarget

sealed interface NotificationsEvent {
    data class OpenTarget(val target: PushTarget) : NotificationsEvent
}
