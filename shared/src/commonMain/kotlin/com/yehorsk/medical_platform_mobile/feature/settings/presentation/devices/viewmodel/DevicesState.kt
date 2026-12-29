package com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.viewmodel

import com.yehorsk.medical_platform_mobile.feature.settings.domain.model.DeviceSession
import com.yehorsk.medical_platform_mobile.util.UiText

data class DevicesState(
    val sessions: List<DeviceSession> = emptyList(),
    val newSessionId: String? = null,
    val isLoading: Boolean = false,
    val error: UiText? = null,
    val confirmation: EndSessionTarget? = null,
    val isEnding: Boolean = false
) {
    val hasOtherSessions: Boolean get() = sessions.any { !it.isCurrent }
}

sealed interface EndSessionTarget {
    data class One(val session: DeviceSession) : EndSessionTarget
    data object Others : EndSessionTarget
}
