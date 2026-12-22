package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_details.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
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

@OptIn(FlowPreview::class)
class ExportDetailsViewModel(
    private val medicalRecordService: MedicalRecordService,
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val exportId = savedStateHandle.get<String>("exportId")
        ?.takeIf { it.isNotBlank() }
        ?: throw IllegalStateException("Export id is missing")

    private var hasLoadedInitialData = false
    private var loadJob: Job? = null

    private val eventChannel = Channel<ExportDetailsEvent>()
    val events = eventChannel.receiveAsFlow()

    private val _uiState = MutableStateFlow(ExportDetailsState())
    val uiState = _uiState
        .onStart {
            if (!hasLoadedInitialData) {
                getExport()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ExportDetailsState()
        )

    init {
        observeConnectivity()
    }

    fun onAction(action: ExportDetailsAction) {
        when (action) {
            ExportDetailsAction.OnGoBackClicked -> {}
            ExportDetailsAction.OnOpenPdfClicked -> {}
            ExportDetailsAction.OnDeleteClicked -> _uiState.update { it.copy(showDeleteDialog = true) }
            ExportDetailsAction.OnDismissDeleteDialog -> _uiState.update {
                if (it.isDeleting) it else it.copy(showDeleteDialog = false)
            }
            ExportDetailsAction.OnConfirmDelete -> deleteExport()
        }
    }

    private fun observeConnectivity() {
        connectivityObserver.isConnected
            .debounce(1.seconds)
            .distinctUntilChanged()
            .drop(1)
            .onEach { connected ->
                _uiState.update { it.copy(isConnected = connected) }
                if (connected) getExport()
            }
            .launchIn(viewModelScope)
    }

    private fun getExport() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            medicalRecordService
                .getExport(exportId)
                .onSuccess { export ->
                    _uiState.update { it.copy(export = export, isLoading = false) }
                }
                .onFailure { error ->
                    mainLogger.debug("Export details error: $error")
                    _uiState.update { it.copy(isLoading = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private fun deleteExport() {
        if (_uiState.value.isDeleting) return
        _uiState.update { it.copy(isDeleting = true) }
        viewModelScope.launch {
            medicalRecordService
                .deleteExport(exportId)
                .onSuccess { message ->
                    _uiState.update { it.copy(showDeleteDialog = false) }
                    eventChannel.send(ExportDetailsEvent.ExportDeleted(exportId))
                    message.ifBlank { null }?.let { SnackbarController.sendEvent(SnackbarEvent(message = it)) }
                }
                .onFailure { error ->
                    mainLogger.debug("Export delete error: $error")
                    _uiState.update { it.copy(isDeleting = false, showDeleteDialog = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }
}
