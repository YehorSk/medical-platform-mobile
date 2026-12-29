package com.yehorsk.medical_platform_mobile.core.util

import com.yehorsk.medical_platform_mobile.util.UiText
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class AuthEventManager {
    private val _authEvents = Channel<AuthEvent>(Channel.BUFFERED)
    val authEvents = _authEvents.receiveAsFlow()

    fun triggerSignedOut(message: UiText?) {
        _authEvents.trySend(AuthEvent.SignedOut(message))
    }

    fun triggerTermsRequired() {
        _authEvents.trySend(AuthEvent.TermsRequired)
    }
}

sealed interface AuthEvent {
    data class SignedOut(val message: UiText?) : AuthEvent
    data object TermsRequired : AuthEvent
}