package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_version.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.initialRegion
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toHitRegions
import com.yehorsk.medical_platform_mobile.util.getGender
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RecordVersionViewModel(
    private val medicalRecordService: MedicalRecordService,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val recordId = savedStateHandle.get<String>("recordId")
        ?.takeIf { it.isNotBlank() }
        ?: throw IllegalStateException("Medical record id is missing")

    private val number = savedStateHandle.get<Int>("number")
        ?: throw IllegalStateException("Medical record version is missing")

    private val _uiState = MutableStateFlow(
        RecordVersionState(patientGender = getGender(savedStateHandle.get<String>("patientGender")))
    )
    val uiState = _uiState.asStateFlow()

    init {
        loadVersion()
    }

    fun onAction(action: RecordVersionAction) {
        when (action) {
            RecordVersionAction.OnGoBackClicked -> {}
            RecordVersionAction.OnRetryClicked -> loadVersion()
            is RecordVersionAction.OnShowAnatomyChanged -> _uiState.update { it.copy(showAnatomy = action.value) }
            is RecordVersionAction.OnRegionSelected -> _uiState.update { it.copy(selectedRegion = action.region) }
        }
    }

    private fun loadVersion() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            medicalRecordService
                .getMedicalRecordVersion(recordId, number)
                .onSuccess { details ->
                    _uiState.update {
                        it.copy(
                            details = details,
                            highlightedParts = details.bodyParts.toHitRegions(),
                            selectedRegion = details.bodyParts.initialRegion(),
                            isLoading = false
                        )
                    }
                }
                .onFailure { error -> _uiState.update { it.copy(isLoading = false, error = error.toUiText()) } }
        }
    }
}
