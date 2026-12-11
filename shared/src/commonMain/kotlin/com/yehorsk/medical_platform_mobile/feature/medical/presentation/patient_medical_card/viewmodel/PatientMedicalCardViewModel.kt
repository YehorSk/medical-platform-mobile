package com.yehorsk.medical_platform_mobile.feature.medical.presentation.patient_medical_card.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalCardService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PatientMedicalCardViewModel(
    private val medicalCardService: MedicalCardService,
    private val mainLogger: MainLogger,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val patientId = savedStateHandle.get<String>("patientId")
        ?.takeIf { it.isNotBlank() }
        ?: throw IllegalStateException("Patient id is missing")

    private var hasLoadedInitialData = false

    private val _uiState = MutableStateFlow(PatientMedicalCardState())
    val uiState = _uiState
        .onStart {
            if (!hasLoadedInitialData) {
                getMedicalCard()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = PatientMedicalCardState()
        )

    private fun getMedicalCard() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            medicalCardService
                .getPatientById(patientId)
                .onSuccess { response ->
                    mainLogger.debug("PatientMedicalCard ${response.data}")
                    _uiState.update {
                        it.copy(
                            medicalCard = response.data,
                            isLoading = false
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }
}
