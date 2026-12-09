package com.yehorsk.medical_platform_mobile.feature.connections.presentation.find_patient.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectivityObserver
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.connections.domain.models.request.GetMyPatientsWithFilter
import com.yehorsk.medical_platform_mobile.feature.connections.domain.service.PatientHasDoctorService
import kotlinx.coroutines.flow.map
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

private const val PATIENTS_PAGE_SIZE = 100

@OptIn(FlowPreview::class)
class FindPatientViewModel(
    private val patientHasDoctorService: PatientHasDoctorService,
    private val mainLogger: MainLogger,
    private val connectivityObserver: ConnectivityObserver
): ViewModel() {

    private var hasLoadedInitialData = false
    private var patientsJob: Job? = null

    private val _uiState = MutableStateFlow(FindPatientState())

    private val searchFlow = _uiState
        .map { it.filter.search }
        .distinctUntilChanged()
        .drop(1)
        .debounce(1.seconds)
        .onEach { getMyPatients() }

    val uiState = _uiState
        .onStart {
            if(!hasLoadedInitialData){
                searchFlow.launchIn(viewModelScope)
                getMyPatients()
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = _uiState.value
        )

    init {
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

    private fun getMyPatients(){
        patientsJob?.cancel()
        patientsJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            patientHasDoctorService
                .searchMyPatients(
                    request = _uiState.value.filter,
                    page = 0,
                    size = PATIENTS_PAGE_SIZE
                )
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            patients = response.content,
                            isLoading = false
                        )
                    }
                    mainLogger.debug("My patients response: $response")
                }
                .onFailure { dataErrorRemote ->
                    _uiState.update { it.copy(isLoading = false) }
                    SnackbarController.sendEvent(SnackbarEvent(error = dataErrorRemote))
                }
        }
    }

}
