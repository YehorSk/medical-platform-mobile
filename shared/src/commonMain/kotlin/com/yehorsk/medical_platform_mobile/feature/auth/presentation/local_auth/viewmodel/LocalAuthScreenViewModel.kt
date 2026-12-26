package com.yehorsk.medical_platform_mobile.feature.auth.presentation.local_auth.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLockManager
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.model.UserRole
import com.yehorsk.medical_platform_mobile.core.domain.repository.PinStorage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.auth.domain.AuthService
import com.yehorsk.medical_platform_mobile.navigation.Screen
import com.yehorsk.medical_platform_mobile.navigation.navTypes.serializableType
import com.yehorsk.medical_platform_mobile.util.UiText
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.error_pin_incorrect
import medicalplatformmobile.shared.generated.resources.error_pin_invalid
import medicalplatformmobile.shared.generated.resources.error_pin_mismatch
import medicalplatformmobile.shared.generated.resources.error_pin_required
import medicalplatformmobile.shared.generated.resources.error_pin_weak
import kotlin.reflect.typeOf

class LocalAuthScreenViewModel(
    private val pinStorage: PinStorage,
    private val mainLogger: MainLogger,
    private val authService: AuthService,
    private val sessionStorage: SessionStorage,
    private val appLockManager: AppLockManager,
    savedStateHandle: SavedStateHandle,
): ViewModel() {

    private val eventChannel = Channel<LocalAuthEvent>()
    val events = eventChannel.receiveAsFlow()

    // Only touched on the main thread (onAction + viewModelScope), so a plain var is enough
    private var isSubmitting = false

    // The user comes from the route, so it is known before any PIN check runs.
    private val route = savedStateHandle.toRoute<Screen.LocalAuth>(
        typeMap = mapOf(typeOf<UserRole>() to serializableType<UserRole>())
    )

    private val _uiState = MutableStateFlow(
        LocalAuthState(
            userId = route.userId,
            userRole = route.userRole
        )
    )
    val uiState: StateFlow<LocalAuthState> = _uiState.asStateFlow()

    init {
        // Runs once per ViewModel: re-running on resubscribe would reset an in-progress
        // CREATE -> CONFIRM flow.
        checkPinExists()
    }

    fun onAction(action: LocalAuthAction){
        when(action){
            is LocalAuthAction.OnPinChanged -> onPinChanged(action.value)
            is LocalAuthAction.OnConfirmPinChanged -> onConfirmPinChanged(action.value)
            LocalAuthAction.OnCheckPinClicked -> onCheckClicked()
            LocalAuthAction.OnRetrySessionCheck -> checkPinExists()
            LocalAuthAction.OnForgotPinConfirmed -> onForgotPinConfirmed()
        }
    }

    private fun onFormValidate(){
        _uiState.update {
            it.copy(
                isFormValid = when(it.localAuthType){
                    LocalAuthType.CREATE_PIN -> isNewPinValid(it.pinCode)
                    LocalAuthType.CONFIRM_PIN -> isNewPinValid(it.pinCodeConfirm)
                    LocalAuthType.ENTER_PIN -> isPinValid(it.pinCode)
                    null -> false
                }
            )
        }
    }

    private fun onConfirmPinChanged(value: String) {
        _uiState.update {
            it.copy(
                pinCodeConfirm = value,
                error = null
            )
        }
        onFormValidate()
    }

    private fun onPinChanged(value: String) {
        _uiState.update {
            it.copy(
                pinCode = value,
                error = null
            )
        }
        onFormValidate()
    }

    private suspend fun unlock() {
        appLockManager.markUnlocked()
        eventChannel.send(LocalAuthEvent.Success)
    }

    private fun DataError.Remote.isSessionRejected(): Boolean =
        this == DataError.Remote.Status.UNAUTHORIZED ||
                this == DataError.Remote.Status.FORBIDDEN

    private fun checkPinExists() {
        val id = route.userId

        _uiState.update {
            it.copy(
                isLoading = true,
                sessionCheckError = null
            )
        }

        viewModelScope.launch {
            val sessionCheck = authService.me()
            if (sessionCheck is Result.Failure) {
                if (sessionCheck.error.isSessionRejected()) {
                    sessionStorage.clearAuthData()
                    _uiState.update { it.copy(isLoading = false) }
                    eventChannel.send(LocalAuthEvent.SessionExpired)
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            sessionCheckError = sessionCheck.error
                        )
                    }
                }
                return@launch
            }

            val hasPin = pinStorage.hasPin(id)

            // A lockout interrupted earlier (e.g. app killed mid-way) must still apply
            if (hasPin && pinStorage.getFailedAttempts() >= MAX_PIN_ATTEMPTS) {
                lockOut()
                return@launch
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    localAuthType = if (hasPin) {
                        LocalAuthType.ENTER_PIN
                    } else {
                        LocalAuthType.CREATE_PIN
                    }
                )
            }
        }
    }

    private fun onCheckClicked() {
        // A fast double tap would otherwise run two checks at once: two failed
        // attempts counted for one wrong PIN, or unlock() called twice
        if (isSubmitting) return
        isSubmitting = true

        val id = route.userId
        viewModelScope.launch {
            try {
                submit(id)
            } finally {
                isSubmitting = false
            }
        }
    }

    // Same wipe as a lockout: the only way back in is a full login with the password
    private fun onForgotPinConfirmed() {
        if (isSubmitting) return
        isSubmitting = true

        viewModelScope.launch {
            try {
                lockOut(LocalAuthEvent.PinForgotten)
            } finally {
                isSubmitting = false
            }
        }
    }

    private suspend fun submit(id: String) {
        when(_uiState.value.localAuthType){
            // Still checking whether a PIN exists: nothing to submit yet
            null -> return
            LocalAuthType.CREATE_PIN -> {
                if (!isNewPinValid(_uiState.value.pinCode)) {
                    _uiState.update {
                        it.copy(
                            error = UiText.Resource(UiRes.string.error_pin_invalid)
                        )
                    }
                    return
                }

                // Only checked when creating: an existing weak PIN must still unlock
                if (isPinWeak(_uiState.value.pinCode)) {
                    _uiState.update {
                        it.copy(
                            error = UiText.Resource(UiRes.string.error_pin_weak)
                        )
                    }
                    return
                }

                _uiState.update {
                    it.copy(
                        localAuthType = LocalAuthType.CONFIRM_PIN,
                        pinCodeConfirm = "",
                        error = null
                    )
                }
                onFormValidate()
            }
            LocalAuthType.CONFIRM_PIN -> {
                if (_uiState.value.pinCode != _uiState.value.pinCodeConfirm) {
                    _uiState.update {
                        it.copy(
                            localAuthType = LocalAuthType.CREATE_PIN,
                            pinCode = "",
                            pinCodeConfirm = "",
                            isFormValid = false,
                            error = UiText.Resource(UiRes.string.error_pin_mismatch)
                        )
                    }
                    return
                }
                // Never overwrite an existing PIN: CREATE/CONFIRM must only be
                // reachable when no PIN is stored for this account.
                if (pinStorage.hasPin(id)) {
                    mainLogger.error("Refusing to overwrite existing PIN")
                    _uiState.update {
                        it.copy(
                            localAuthType = LocalAuthType.ENTER_PIN,
                            pinCode = "",
                            pinCodeConfirm = "",
                            isFormValid = false,
                            error = null
                        )
                    }
                    return
                }
                pinStorage.setPin(id, _uiState.value.pinCode)
                unlock()
            }
            LocalAuthType.ENTER_PIN -> {
                if (!isPinValid(_uiState.value.pinCode)) {
                    _uiState.update {
                        it.copy(
                            error = UiText.Resource(UiRes.string.error_pin_required)
                        )
                    }
                    return
                }

                val isCorrect = pinStorage.verifyPin(
                    id,
                    _uiState.value.pinCode
                )

                if (isCorrect) {
                    pinStorage.resetFailedAttempts()
                    unlock()
                } else {
                    val attempts = pinStorage.registerFailedAttempt()
                    if (attempts >= MAX_PIN_ATTEMPTS) {
                        lockOut()
                    } else {
                        _uiState.update {
                            it.copy(
                                pinCode = "",
                                isFormValid = false,
                                error = UiText.Resource(UiRes.string.error_pin_incorrect)
                            )
                        }
                    }
                }
            }
        }
    }

    /**
     * Too many wrong PINs: revoke the session on the server (best effort) and wipe
     * the local tokens and PIN, so restarting the app can't grant more attempts.
     */
    private suspend fun lockOut(
        event: LocalAuthEvent = LocalAuthEvent.TooManyFailedAttempts
    ) {
        _uiState.update { it.copy(isLoading = true) }
        authService.logout()
        sessionStorage.clearAuthData()
        pinStorage.clearPin()
        _uiState.update { it.copy(isLoading = false) }
        eventChannel.send(event)
    }

    private fun isNewPinValid(pin: String): Boolean {
        return pin.length == NEW_PIN_LENGTH &&
                pin.all(Char::isDigit)
    }

    private fun isPinValid(pin: String): Boolean {
        return pin.length in 4..6 &&
                pin.all(Char::isDigit)
    }

    /** All one digit (0000, 111111) or a straight run up/down (1234, 654321). */
    private fun isPinWeak(pin: String): Boolean {
        val steps = pin.zipWithNext { a, b -> b.digitToInt() - a.digitToInt() }
        return steps.all { it == 0 } ||
                steps.all { it == 1 } ||
                steps.all { it == -1 }
    }

    private companion object {
        const val MAX_PIN_ATTEMPTS = 5
        const val NEW_PIN_LENGTH = 6
    }

}
