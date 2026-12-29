package com.yehorsk.medical_platform_mobile.feature.auth.presentation.terms.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.domain.repository.setTermsAccepted
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.auth.domain.AuthService
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class TermsViewModel(
    private val authService: AuthService,
    private val sessionStorage: SessionStorage
) : ViewModel() {

    private val eventChannel = Channel<TermsEvent>()
    val events = eventChannel.receiveAsFlow()

    private val _uiState = MutableStateFlow(TermsState())
    val uiState = _uiState.asStateFlow()

    fun onAction(action: TermsAction) {
        when (action) {
            TermsAction.OnAcceptClicked -> acceptTerms()
        }
    }

    private fun acceptTerms() {
        if (_uiState.value.isAccepting) return
        _uiState.update { it.copy(isAccepting = true) }
        viewModelScope.launch {
            authService
                .acceptTerms()
                .onSuccess { response ->
                    sessionStorage.setTermsAccepted(response.data.termsAccepted)
                    SnackbarController.sendEvent(SnackbarEvent(message = response.message))
                    eventChannel.send(TermsEvent.Accepted)
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isAccepting = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }
}
