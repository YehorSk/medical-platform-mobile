package com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_patient.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.data.paging.pagingFlow
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.request.GetMyPatientsWithFilter
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.response.MyPatientSummary
import com.yehorsk.medical_platform_mobile.feature.connections.domain.service.PatientHasDoctorService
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
class FindPatientViewModel(
    private val patientHasDoctorService: PatientHasDoctorService,
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver
): ViewModel() {

    private val reloadTrigger = MutableStateFlow(0)

    private val _uiState = MutableStateFlow(FindPatientState())

    private val searchFlow = _uiState
        .map { it.filter.search }
        .distinctUntilChanged()
        .drop(1)
        .debounce(1.seconds)
        .onEach { getMyPatients() }

    val uiState = _uiState.asStateFlow()

    val patients: Flow<PagingData<MyPatientSummary>> = reloadTrigger
        .flatMapLatest {
            val filter = _uiState.value.filter
            pagingFlow(itemId = { it.relationId }) { page, size ->
                patientHasDoctorService.searchMyPatients(filter, page, size)
                    .onFailure { error -> mainLogger.debug("My patients error: $error") }
            }
        }
        .cachedIn(viewModelScope)

    init {
        searchFlow.launchIn(viewModelScope)
        observeConnectivity()
    }

    fun onAction(action: FindPatientAction){
        when(action){
            is FindPatientAction.OnPatientClicked -> {}
            is FindPatientAction.OnSearchTextChanged -> _uiState.update {
                it.copy(filter = it.filter.copy(search = action.value))
            }
            FindPatientAction.OnFiltersClicked -> _uiState.update {
                it.copy(showFilterSheet = true, filterDraft = it.filter)
            }
            FindPatientAction.OnDismissFilters -> _uiState.update {
                it.copy(showFilterSheet = false)
            }
            is FindPatientAction.OnGenderClicked -> updateDraft { draft ->
                val genders = draft.genders
                draft.copy(genders = if (action.gender in genders) genders - action.gender else genders + action.gender)
            }
            is FindPatientAction.OnBloodTypeClicked -> updateDraft { draft ->
                val types = draft.bloodTypes
                draft.copy(bloodTypes = if (action.bloodType in types) types - action.bloodType else types + action.bloodType)
            }
            is FindPatientAction.OnBornFromChanged -> updateDraft { it.copy(bornFrom = action.date) }
            is FindPatientAction.OnBornToChanged -> updateDraft { it.copy(bornTo = action.date) }
            is FindPatientAction.OnSortDirectionChanged -> updateDraft { it.copy(sortDirection = action.direction) }
            FindPatientAction.OnClearFiltersClicked -> updateDraft {
                GetMyPatientsWithFilter(search = it.search)
            }
            FindPatientAction.OnApplyFiltersClicked -> {
                val draft = _uiState.value.filterDraft
                if (draft.hasInvalidRange) return
                _uiState.update {
                    it.copy(
                        showFilterSheet = false,
                        filter = draft.copy(search = it.filter.search)
                    )
                }
                getMyPatients()
            }
        }
    }

    private fun updateDraft(transform: (GetMyPatientsWithFilter) -> GetMyPatientsWithFilter) {
        _uiState.update { it.copy(filterDraft = transform(it.filterDraft)) }
    }

    private fun observeConnectivity() {
        connectivityObserver.isConnected
            .debounce(1.seconds)
            .distinctUntilChanged()
            .drop(1)
            .onEach { connected ->
                mainLogger.debug("Connectivity = $connected")
                _uiState.update { it.copy(isConnected = connected) }
                if(connected) {
                    getMyPatients()
                }
            }
            .launchIn(viewModelScope)
    }

    private fun getMyPatients() {
        reloadTrigger.update { it + 1 }
    }

}
