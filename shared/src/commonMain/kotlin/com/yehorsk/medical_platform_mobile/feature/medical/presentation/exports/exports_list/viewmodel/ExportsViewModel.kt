package com.yehorsk.medical_platform_mobile.feature.medical.presentation.exports.exports_list.viewmodel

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
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@OptIn(FlowPreview::class)
class ExportsViewModel(
    private val medicalRecordService: MedicalRecordService,
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private var hasLoadedInitialData = false
    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(ExportsState())
    val uiState = _uiState
        .onStart {
            if (!hasLoadedInitialData) {
                loadFirstPage()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = ExportsState()
        )

    init {
        observeConnectivity()
        observeDeletedExports()
    }

    fun onAction(action: ExportsAction) {
        when (action) {
            ExportsAction.OnGoBackClicked -> {}
            is ExportsAction.OnExportClicked -> {}
            ExportsAction.OnLoadMore -> loadNextPage()
        }
    }

    private fun observeDeletedExports() {
        savedStateHandle.getStateFlow<String?>(DELETED_EXPORT_ID_KEY, null)
            .filterNotNull()
            .onEach { deletedId ->
                _uiState.update { state -> state.copy(exports = state.exports.filterNot { it.id == deletedId }) }
                savedStateHandle[DELETED_EXPORT_ID_KEY] = null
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
                if (connected) loadFirstPage()
            }
            .launchIn(viewModelScope)
    }

    private fun loadFirstPage() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, isLoadingMore = false) }
            medicalRecordService
                .getMyExports(page = 0, size = PAGE_SIZE)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            exports = response.content,
                            isLoading = false,
                            nextPage = 1,
                            hasNext = response.hasNext
                        )
                    }
                }
                .onFailure { error ->
                    mainLogger.debug("Exports error: $error")
                    _uiState.update { it.copy(isLoading = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private fun loadNextPage() {
        val state = _uiState.value
        if (!state.hasNext || state.isLoading || state.isLoadingMore) return
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMore = true) }
            medicalRecordService
                .getMyExports(page = state.nextPage, size = PAGE_SIZE)
                .onSuccess { response ->
                    _uiState.update { current ->
                        val knownIds = current.exports.map { it.id }.toSet()
                        current.copy(
                            exports = current.exports + response.content.filterNot { it.id in knownIds },
                            isLoadingMore = false,
                            nextPage = current.nextPage + 1,
                            hasNext = response.hasNext
                        )
                    }
                }
                .onFailure { error ->
                    mainLogger.debug("Exports next page error: $error")
                    _uiState.update { it.copy(isLoadingMore = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    companion object {
        const val DELETED_EXPORT_ID_KEY = "deletedExportId"
        private const val PAGE_SIZE = 20
    }
}
