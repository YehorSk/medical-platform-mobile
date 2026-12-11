package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.medical_files.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.AttachmentsFilter
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

@OptIn(FlowPreview::class)
class MedicalFilesViewModel(
    private val medicalRecordService: MedicalRecordService,
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val patientId = savedStateHandle.get<String>("patientId")?.takeIf { it.isNotBlank() }

    private var hasLoadedInitialData = false
    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(MedicalFilesState())

    private val searchFlow = _uiState
        .map { it.filter.search }
        .distinctUntilChanged()
        .drop(1)
        .debounce(1.seconds)
        .onEach { getFiles() }

    val uiState = _uiState
        .onStart {
            if (!hasLoadedInitialData) {
                searchFlow.launchIn(viewModelScope)
                getFiles()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = MedicalFilesState()
        )

    init {
        observeConnectivity()
    }

    fun onAction(action: MedicalFilesAction) {
        when (action) {
            MedicalFilesAction.OnGoBackClicked -> {}
            is MedicalFilesAction.OnFileClicked -> {}
            is MedicalFilesAction.OnSearchTextChanged -> _uiState.update {
                it.copy(filter = it.filter.copy(search = action.value))
            }
            MedicalFilesAction.OnFiltersClicked -> _uiState.update {
                it.copy(showFilterSheet = true, filterDraft = it.filter)
            }
            MedicalFilesAction.OnDismissFilters -> _uiState.update {
                it.copy(showFilterSheet = false)
            }
            is MedicalFilesAction.OnRecordTypeClicked -> updateDraft {
                it.copy(recordTypes = it.recordTypes.toggle(action.type))
            }
            is MedicalFilesAction.OnKindClicked -> updateDraft {
                it.copy(kinds = it.kinds.toggle(action.kind))
            }
            is MedicalFilesAction.OnStatusClicked -> updateDraft {
                it.copy(statuses = it.statuses.toggle(action.status))
            }
            is MedicalFilesAction.OnFromDateChanged -> updateDraft { it.copy(from = action.date) }
            is MedicalFilesAction.OnToDateChanged -> updateDraft { it.copy(to = action.date) }
            is MedicalFilesAction.OnSortDirectionChanged -> updateDraft { it.copy(sortDirection = action.direction) }
            MedicalFilesAction.OnClearFiltersClicked -> updateDraft { AttachmentsFilter(search = it.search) }
            MedicalFilesAction.OnApplyFiltersClicked -> {
                val draft = _uiState.value.filterDraft
                if (draft.hasInvalidRange) return
                _uiState.update {
                    it.copy(
                        showFilterSheet = false,
                        filter = draft.copy(search = it.filter.search)
                    )
                }
                getFiles()
            }
        }
    }

    private fun <T> Set<T>.toggle(item: T): Set<T> = if (item in this) this - item else this + item

    private fun updateDraft(transform: (AttachmentsFilter) -> AttachmentsFilter) {
        _uiState.update { it.copy(filterDraft = transform(it.filterDraft)) }
    }

    private fun observeConnectivity() {
        connectivityObserver.isConnected
            .debounce(1.seconds)
            .distinctUntilChanged()
            .drop(1)
            .onEach { connected ->
                _uiState.update { it.copy(isConnected = connected) }
                if (connected) getFiles()
            }
            .launchIn(viewModelScope)
    }

    private fun getFiles() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            medicalRecordService
                .searchAttachments(
                    filter = _uiState.value.filter,
                    patientId = patientId,
                    page = 0,
                    size = MAX_ITEMS
                )
                .onSuccess { response ->
                    _uiState.update { it.copy(files = response.content, isLoading = false) }
                }
                .onFailure { error ->
                    mainLogger.debug("My files error: $error")
                    _uiState.update { it.copy(isLoading = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private companion object {
        const val MAX_ITEMS = 200
    }
}
