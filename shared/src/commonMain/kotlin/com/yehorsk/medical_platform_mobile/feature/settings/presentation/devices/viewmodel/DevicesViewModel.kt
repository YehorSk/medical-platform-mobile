package com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import com.yehorsk.medical_platform_mobile.feature.settings.domain.DeviceSessionService
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DevicesViewModel(
    private val deviceSessionService: DeviceSessionService
) : ViewModel() {

    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(DevicesState())
    val uiState = _uiState.asStateFlow()

    init {
        loadSessions()
    }

    fun onAction(action: DevicesAction) {
        when (action) {
            DevicesAction.OnGoBackClicked -> Unit
            DevicesAction.OnRetryClicked -> loadSessions()
            is DevicesAction.OnNewSessionOpened -> showNewSession(action.sessionId)
            is DevicesAction.OnEndSessionClicked ->
                _uiState.update { it.copy(confirmation = EndSessionTarget.One(action.session)) }
            DevicesAction.OnEndOthersClicked ->
                _uiState.update { it.copy(confirmation = EndSessionTarget.Others) }
            DevicesAction.OnConfirmClicked -> endSessions()
            DevicesAction.OnDismissConfirmation ->
                _uiState.update { if (it.isEnding) it else it.copy(confirmation = null) }
        }
    }

    private fun loadSessions() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            deviceSessionService
                .getSessions()
                .onSuccess { sessions ->
                    _uiState.update {
                        it.copy(sessions = sessions.sortedByDescending { session -> session.isCurrent }, isLoading = false)
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.toUiText()) }
                }
        }
    }

    private fun showNewSession(sessionId: String) {
        _uiState.update { it.copy(newSessionId = sessionId) }
        val isListed = _uiState.value.sessions.any { it.id == sessionId }
        if (!isListed && loadJob?.isActive != true) loadSessions()
    }

    private fun endSessions() {
        val target = _uiState.value.confirmation ?: return
        if (_uiState.value.isEnding) return
        _uiState.update { it.copy(isEnding = true) }
        viewModelScope.launch {
            val result = when (target) {
                is EndSessionTarget.One -> deviceSessionService.endSession(target.session.id)
                EndSessionTarget.Others -> deviceSessionService.endOtherSessions()
            }
            _uiState.update { it.copy(isEnding = false, confirmation = null) }
            result
                .onSuccess { response ->
                    loadSessions()
                    SnackbarController.sendEvent(SnackbarEvent(message = response.message))
                }
                .onFailure { error ->
                    if (error == DataError.Remote.Status.NOT_FOUND) loadSessions()
                    else SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }
}
