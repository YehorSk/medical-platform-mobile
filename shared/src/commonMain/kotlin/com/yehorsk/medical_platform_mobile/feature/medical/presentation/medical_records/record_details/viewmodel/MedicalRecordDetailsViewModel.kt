package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel

import com.yehorsk.medical_platform_mobile.util.getGender
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyPartSelection
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.BodyRegion
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.backBodyRegions
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.body.frontBodyRegions
import com.yehorsk.medical_platform_mobile.util.UiText
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.record_export_requested

@OptIn(FlowPreview::class)
class MedicalRecordDetailsViewModel(
    private val medicalRecordService: MedicalRecordService,
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val recordId = savedStateHandle.get<String>("recordId")
        ?.takeIf { it.isNotBlank() }
        ?: throw IllegalStateException("Medical record id is missing")

    private var hasLoadedInitialData = false
    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(
        MedicalRecordDetailsState(patientGender = getGender(savedStateHandle.get<String>("patientGender")))
    )
    val uiState = _uiState
        .onStart {
            if (!hasLoadedInitialData) {
                getRecord()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MedicalRecordDetailsState()
        )

    init {
        observeConnectivity()
    }

    fun onAction(action: MedicalRecordDetailsAction) {
        when (action) {
            MedicalRecordDetailsAction.OnGoBackClicked -> {}
            is MedicalRecordDetailsAction.OnShowAnatomyChanged -> _uiState.update {
                it.copy(showAnatomy = action.value)
            }
            is MedicalRecordDetailsAction.OnRegionSelected -> _uiState.update {
                it.copy(selectedRegion = action.region)
            }
            is MedicalRecordDetailsAction.OnAttachmentClicked -> {}
            MedicalRecordDetailsAction.OnRequestExportClicked -> requestExport()
        }
    }

    private fun requestExport() {
        if (_uiState.value.isRequestingExport) return
        _uiState.update { it.copy(isRequestingExport = true) }
        viewModelScope.launch {
            medicalRecordService
                .requestExport(recordId)
                .onSuccess {
                    _uiState.update { it.copy(isRequestingExport = false) }
                    SnackbarController.sendEvent(
                        SnackbarEvent(message = UiText.Resource(UiRes.string.record_export_requested).asStringAsync())
                    )
                }
                .onFailure { error ->
                    mainLogger.debug("Medical record export error: $error")
                    _uiState.update { it.copy(isRequestingExport = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private fun observeConnectivity() {
        connectivityObserver.isConnected
            .debounce(1.seconds)
            .distinctUntilChanged()
            .drop(1)
            .onEach { connected ->
                _uiState.update { it.copy(isConnected = connected) }
                if (connected) getRecord()
            }
            .launchIn(viewModelScope)
    }

    private fun getRecord() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            medicalRecordService
                .getMedicalRecord(recordId)
                .onSuccess { record ->
                    _uiState.update {
                        it.copy(
                            record = record,
                            patientGender = record.patientGender ?: it.patientGender,
                            isLoading = false,
                            highlightedParts = record.toHitRegions(),
                            selectedRegion = record.initialRegion()
                        )
                    }
                }
                .onFailure { error ->
                    mainLogger.debug("Medical record details error: $error")
                    _uiState.update { it.copy(isLoading = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private fun MedicalRecordDetails.toHitRegions() = bodyParts.toSet().let { selected ->
        (frontBodyRegions + backBodyRegions).filter {
            BodyPartSelection(part = it.part, region = it.region) in selected
        }
    }

    private fun MedicalRecordDetails.initialRegion() =
        if (bodyParts.isNotEmpty() && bodyParts.all { it.region == BodyRegion.BACK }) BodyRegion.BACK
        else BodyRegion.FRONT
}
