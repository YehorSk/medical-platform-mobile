package com.yehorsk.medical_platform_mobile.feature.settings.presentation.update_password.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.data.session.SessionManager
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.settings.domain.SettingsService
import com.yehorsk.medical_platform_mobile.util.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.password_changed_relogin

class UpdatePasswordViewModel(
    private val settingsService: SettingsService,
    private val sessionManager: SessionManager
): ViewModel() {

    private val _uiState = MutableStateFlow(UpdatePasswordState())
    val uiState = _uiState
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UpdatePasswordState()
        )

    fun onAction(action: UpdatePasswordAction) {
        when (action) {
            is UpdatePasswordAction.OnCurrentPasswordChanged -> {
                _uiState.update {
                    it.copy(form = it.form.copy(currentPassword = action.value))
                }
                validate()
            }

            is UpdatePasswordAction.OnNewPasswordChanged -> {
                _uiState.update {
                    it.copy(form = it.form.copy(password = action.value))
                }
                validate()
            }

            is UpdatePasswordAction.OnNewPasswordConfirmChanged -> {
                _uiState.update {
                    it.copy(form = it.form.copy(passwordConfirm = action.value))
                }
                validate()
            }
            UpdatePasswordAction.OnSubmit -> {
                updatePassword()
            }

            UpdatePasswordAction.OnGoBackClicked -> {

            }

            UpdatePasswordAction.ChangeCurrentPwdVisibility -> {
                _uiState.update { it.copy(currentPwdVisible = !it.currentPwdVisible) }
            }

            UpdatePasswordAction.ChangePwdConfirmVisibility -> {
                _uiState.update { it.copy(pwdConfirmVisible = !it.pwdConfirmVisible) }
            }

            UpdatePasswordAction.ChangePwdVisibility -> {
                _uiState.update { it.copy(pwdVisible = !it.pwdVisible) }
            }
        }
    }

    private fun updatePassword() {
        viewModelScope.launch {
            _uiState.update { it.copy(
                isLoading = true
            ) }
            settingsService
                .updatePassword(_uiState.value.form)
                .onSuccess { _ ->
                    _uiState.update {
                        it.copy(
                            form = UpdatePwdForm(),
                            isValid = false,
                            isLoading = false
                        )
                    }
                    sessionManager.signOut(UiText.Resource(UiRes.string.password_changed_relogin))
                }.onFailure { dataErrorRemote ->
                    _uiState.update { it.copy(
                        isLoading = false
                    ) }
                    SnackbarController.sendEvent(
                        event = SnackbarEvent(
                            error = dataErrorRemote
                        )
                    )
                }
        }
    }

    private fun validate() {
        val form = _uiState.value.form
        val isValid = form.currentPassword.isNotBlank() &&
                form.password.length >= 12 &&
                form.password == form.passwordConfirm &&
                form.password != form.currentPassword

        _uiState.update { it.copy(isValid = isValid) }
    }

}