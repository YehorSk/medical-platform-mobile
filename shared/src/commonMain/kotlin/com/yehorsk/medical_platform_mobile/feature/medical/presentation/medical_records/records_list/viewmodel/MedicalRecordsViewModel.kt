package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel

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
class MedicalRecordsViewModel(
    private val medicalRecordService: MedicalRecordService,
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver
) : ViewModel() {

    private var hasLoadedInitialData = false
    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(MedicalRecordsState())
    val uiState = _uiState
        .onStart {
            if (!hasLoadedInitialData) {
                getRecords()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MedicalRecordsState()
        )

    init {
        observeConnectivity()
    }

    fun onAction(action: MedicalRecordsAction) {
        when (action) {
            MedicalRecordsAction.OnGoBackClicked -> {}
        }
    }

    private fun observeConnectivity() {
        connectivityObserver.isConnected
            .debounce(1.seconds)
            .distinctUntilChanged()
            .drop(1)
            .onEach { connected ->
                _uiState.update { it.copy(isConnected = connected) }
                if (connected) getRecords()
            }
            .launchIn(viewModelScope)
    }

    private fun getRecords() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            medicalRecordService
                .getMyMedicalRecords(page = 0, size = MAX_ITEMS)
                .onSuccess { response ->
                    _uiState.update { it.copy(records = response.content, isLoading = false) }
                }
                .onFailure { error ->
                    mainLogger.debug("Medical records error: $error")
                    _uiState.update { it.copy(isLoading = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private companion object {
        const val MAX_ITEMS = 200
    }
}
