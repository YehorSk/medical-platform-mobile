package com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel

sealed interface LocalAuthEvent {

    data object Success: LocalAuthEvent

    data object TooManyFailedAttempts: LocalAuthEvent

    data object SessionExpired: LocalAuthEvent

    data object PinForgotten: LocalAuthEvent

}