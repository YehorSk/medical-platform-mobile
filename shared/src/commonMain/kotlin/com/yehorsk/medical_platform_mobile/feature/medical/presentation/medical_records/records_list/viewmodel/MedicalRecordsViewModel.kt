package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.records_list.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.data.paging.pagingFlow
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordSummary
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordsFilter
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlin.time.Duration.Companion.seconds

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class MedicalRecordsViewModel(
    private val medicalRecordService: MedicalRecordService,
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val patientId = savedStateHandle.get<String>("patientId")?.takeIf { it.isNotBlank() }

    private val reloadTrigger = MutableStateFlow(0)

    private val _uiState = MutableStateFlow(MedicalRecordsState())

    // Debounced so typing doesn't hit the server's rate limit
    private val searchFlow = _uiState
        .map { it.filter.search }
        .distinctUntilChanged()
        .drop(1)
        .debounce(1.seconds)
        .onEach { getRecords() }

    val uiState = _uiState.asStateFlow()

    val records: Flow<PagingData<MedicalRecordSummary>> = reloadTrigger
        .flatMapLatest {
            val filter = _uiState.value.filter
            pagingFlow(itemId = { it.id }) { page, size ->
                medicalRecordService.searchMedicalRecords(filter, patientId, page, size)
                    .onFailure { error -> mainLogger.debug("Medical records error: $error") }
            }
        }
        .cachedIn(viewModelScope)

    init {
        searchFlow.launchIn(viewModelScope)
        observeConnectivity()
    }

    fun onAction(action: MedicalRecordsAction) {
        when (action) {
            MedicalRecordsAction.OnGoBackClicked -> {}
            is MedicalRecordsAction.OnRecordClicked -> {}
            MedicalRecordsAction.OnRecordChanged -> getRecords()
            is MedicalRecordsAction.OnSearchTextChanged -> _uiState.update {
                it.copy(filter = it.filter.copy(search = action.value))
            }
            MedicalRecordsAction.OnFiltersClicked -> _uiState.update {
                it.copy(showFilterSheet = true, filterDraft = it.filter)
            }
            MedicalRecordsAction.OnDismissFilters -> _uiState.update {
                it.copy(showFilterSheet = false)
            }
            is MedicalRecordsAction.OnTypeClicked -> updateDraft { draft ->
                val types = draft.types
                draft.copy(types = if (action.type in types) types - action.type else types + action.type)
            }
            is MedicalRecordsAction.OnFromDateChanged -> updateDraft { it.copy(from = action.date) }
            is MedicalRecordsAction.OnToDateChanged -> updateDraft { it.copy(to = action.date) }
            is MedicalRecordsAction.OnHasAttachmentsToggled -> updateDraft { it.copy(hasAttachments = action.value) }
            is MedicalRecordsAction.OnEnteredInErrorToggled -> updateDraft {
                it.copy(includeEnteredInError = action.value)
            }
            is MedicalRecordsAction.OnSortDirectionChanged -> updateDraft { it.copy(sortDirection = action.direction) }
            MedicalRecordsAction.OnClearFiltersClicked -> updateDraft {
                // Search has its own field, so clearing the sheet keeps it
                MedicalRecordsFilter(search = it.search)
            }
            MedicalRecordsAction.OnApplyFiltersClicked -> {
                val draft = _uiState.value.filterDraft
                if (draft.hasInvalidRange) return
                _uiState.update {
                    it.copy(
                        showFilterSheet = false,
                        // Keep the live search text; the draft's copy may be stale
                        filter = draft.copy(search = it.filter.search)
                    )
                }
                getRecords()
            }
        }
    }

    private fun updateDraft(transform: (MedicalRecordsFilter) -> MedicalRecordsFilter) {
        _uiState.update { it.copy(filterDraft = transform(it.filterDraft)) }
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
        reloadTrigger.update { it + 1 }
    }
}
