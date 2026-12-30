package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_history.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecordHistoryViewModel(
    private val medicalRecordService: MedicalRecordService,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val recordId = savedStateHandle.get<String>("recordId")
        ?.takeIf { it.isNotBlank() }
        ?: throw IllegalStateException("Medical record id is missing")

    private val _uiState = MutableStateFlow(RecordHistoryState())
    val uiState = _uiState.asStateFlow()

    init {
        loadVersions()
    }

    fun onAction(action: RecordHistoryAction) {
        when (action) {
            RecordHistoryAction.OnGoBackClicked -> {}
            RecordHistoryAction.OnRetryClicked -> loadVersions()
            is RecordHistoryAction.OnVersionClicked -> {}
        }
    }

    private fun loadVersions() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            medicalRecordService
                .getMedicalRecordVersions(recordId)
                .onSuccess { versions -> _uiState.update { it.copy(versions = versions, isLoading = false) } }
                .onFailure { error -> _uiState.update { it.copy(isLoading = false, error = error.toUiText()) } }
        }
    }
}
