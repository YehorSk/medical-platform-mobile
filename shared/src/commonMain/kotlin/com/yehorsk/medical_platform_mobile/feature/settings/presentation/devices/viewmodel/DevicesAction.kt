package com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.viewmodel

import com.yehorsk.medical_platform_mobile.feature.settings.domain.model.DeviceSession

sealed interface DevicesAction {
    data object OnGoBackClicked : DevicesAction
    data object OnRetryClicked : DevicesAction
    data class OnNewSessionOpened(val sessionId: String) : DevicesAction
    data class OnEndSessionClicked(val session: DeviceSession) : DevicesAction
    data object OnEndOthersClicked : DevicesAction
    data object OnConfirmClicked : DevicesAction
    data object OnDismissConfirmation : DevicesAction
}
