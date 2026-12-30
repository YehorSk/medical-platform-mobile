package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.record_details.viewmodel

import com.yehorsk.medical_platform_mobile.util.getGender
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.initialRegion
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toHitRegions
import com.yehorsk.medical_platform_mobile.util.UiText
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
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
    private val sessionStorage: SessionStorage,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val recordId = savedStateHandle.get<String>("recordId")
        ?.takeIf { it.isNotBlank() }
        ?: throw IllegalStateException("Medical record id is missing")

    private var hasLoadedInitialData = false
    private var loadJob: Job? = null

    private val eventChannel = Channel<MedicalRecordDetailsEvent>(Channel.CONFLATED)
    val events = eventChannel.receiveAsFlow()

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
        observeUser()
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
            MedicalRecordDetailsAction.OnCorrectClicked -> {}
            MedicalRecordDetailsAction.OnHistoryClicked -> {}
            MedicalRecordDetailsAction.OnScreenStarted ->
                if (loadJob?.isCompleted == true && !_uiState.value.showMarkErrorDialog) getRecord()
            MedicalRecordDetailsAction.OnMarkErrorClicked -> _uiState.update {
                it.copy(showMarkErrorDialog = it.canChange)
            }
            is MedicalRecordDetailsAction.OnErrorReasonChanged -> _uiState.update {
                it.copy(errorReason = action.value)
            }
            MedicalRecordDetailsAction.OnMarkErrorConfirmed -> markEnteredInError()
            MedicalRecordDetailsAction.OnMarkErrorDismissed -> _uiState.update {
                if (it.isMarkingError) it else it.copy(showMarkErrorDialog = false, errorReason = "")
            }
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
                    if (error == DataError.Remote.Status.MEDICAL_RECORD_ENTERED_IN_ERROR) getRecord()
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private fun markEnteredInError() {
        val state = _uiState.value
        val record = state.record ?: return
        if (!state.canMarkError) return
        _uiState.update { it.copy(isMarkingError = true) }
        viewModelScope.launch {
            medicalRecordService
                .markEnteredInError(recordId, state.errorReason, record.version)
                .onSuccess { message ->
                    _uiState.update {
                        it.copy(isMarkingError = false, showMarkErrorDialog = false, errorReason = "")
                    }
                    getRecord()
                    if (message.isNotBlank()) SnackbarController.sendEvent(SnackbarEvent(message = message))
                }
                .onFailure { error ->
                    mainLogger.debug("Medical record error mark error: $error")
                    _uiState.update { it.copy(isMarkingError = false, showMarkErrorDialog = false) }
                    if (error in staleRecordErrors) getRecord()
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private fun observeUser() {
        sessionStorage.observeAuthData()
            .onEach { authData ->
                _uiState.update { it.copy(userId = authData?.user?.id, userRole = authData?.user?.getUserRole()) }
            }
            .launchIn(viewModelScope)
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
            val shown = _uiState.value.record
            _uiState.update { it.copy(isLoading = shown == null) }
            medicalRecordService
                .getMedicalRecord(recordId)
                .onSuccess { record ->
                    _uiState.update {
                        it.copy(
                            record = record,
                            patientGender = record.patientGender ?: it.patientGender,
                            isLoading = false,
                            highlightedParts = record.bodyParts.toHitRegions(),
                            selectedRegion = if (shown == null) record.bodyParts.initialRegion() else it.selectedRegion
                        )
                    }
                    if (shown != null && (shown.version != record.version || shown.status != record.status)) {
                        eventChannel.trySend(MedicalRecordDetailsEvent.RecordChanged)
                    }
                }
                .onFailure { error ->
                    mainLogger.debug("Medical record details error: $error")
                    val isGone = error == DataError.Remote.Status.NOT_FOUND || error == DataError.Remote.Status.FORBIDDEN
                    _uiState.update { it.copy(isLoading = false, record = if (isGone) null else it.record) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private companion object {
        val staleRecordErrors = setOf(
            DataError.Remote.Status.MEDICAL_RECORD_VERSION_CONFLICT,
            DataError.Remote.Status.MEDICAL_RECORD_ENTERED_IN_ERROR,
            DataError.Remote.Status.NOT_FOUND
        )
    }
}
