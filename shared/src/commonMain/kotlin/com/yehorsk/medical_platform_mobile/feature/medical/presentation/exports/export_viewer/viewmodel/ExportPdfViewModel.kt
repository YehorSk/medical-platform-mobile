package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.export_viewer.viewmodel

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

@OptIn(FlowPreview::class)
class ExportPdfViewModel(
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

    private val _uiState = MutableStateFlow(ExportPdfState())
    val uiState = _uiState
        .onStart {
            if (!hasLoadedInitialData) {
                load()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ExportPdfState()
        )

    init {
        observeConnectivity()
    }

    fun onAction(action: ExportPdfAction) {
        when (action) {
            ExportPdfAction.OnGoBackClicked -> {}
        }
    }

    private fun observeConnectivity() {
        connectivityObserver.isConnected
            .debounce(1.seconds)
            .distinctUntilChanged()
            .drop(1)
            .onEach { connected ->
                _uiState.update { it.copy(isConnected = connected) }
                if (connected && _uiState.value.bytes == null) load()
            }
            .launchIn(viewModelScope)
    }

    private fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, hasFailed = false) }
            medicalRecordService
                .downloadExport(exportId)
                .onSuccess { bytes ->
                    _uiState.update { it.copy(isLoading = false, bytes = bytes) }
                }
                .onFailure { error ->
                    mainLogger.debug("Export download error: $error")
                    _uiState.update { it.copy(isLoading = false, hasFailed = true) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }
}
