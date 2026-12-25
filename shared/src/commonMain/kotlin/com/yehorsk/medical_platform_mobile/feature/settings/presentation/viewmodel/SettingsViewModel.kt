package com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.data.push.PushTokenManager
import com.yehorsk.medical_platform_mobile.core.domain.model.Specialization
import com.yehorsk.medical_platform_mobile.core.domain.repository.PinStorage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.domain.service.DoctorService
import com.yehorsk.medical_platform_mobile.core.domain.service.ScheduleService
import com.yehorsk.medical_platform_mobile.core.domain.service.SpecializationService
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.feature.auth.data.mappers.toAuthDataDto
import com.yehorsk.medical_platform_mobile.feature.auth.domain.AuthService
import com.yehorsk.medical_platform_mobile.feature.settings.domain.SettingsService
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val sessionStorage: SessionStorage,
    private val pinStorage: PinStorage,
    private val authService: AuthService,
    private val settingsService: SettingsService,
    private val pushTokenManager: PushTokenManager,
    private val doctorService: DoctorService,
    private val scheduleService: ScheduleService,
    private val specializationService: SpecializationService
): ViewModel() {

    private var specializationJob: Job? = null

    private val eventChannel = Channel<SettingsScreenEvent>()
    val events = eventChannel.receiveAsFlow()

    private val _uiState = MutableStateFlow(SettingsState())
    val uiState = _uiState
        .onStart {
            observeAuthData()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = SettingsState()
        )

    fun onAction(action: SettingsAction){
        when(action){
            SettingsAction.OnSaveDataClicked -> { saveData() }
            is SettingsAction.UpdateAddress -> { updateAddress(action.value) }
            is SettingsAction.UpdateEmergencyContactName -> { updateEmergencyContactName(action.value) }
            is SettingsAction.UpdateEmergencyContactPhone -> { updateEmergencyContactPhone(action.value) }
            is SettingsAction.UpdateFirstName -> { updateFirstName(action.value) }
            is SettingsAction.UpdatePhone -> { updatePhone(action.value) }
            is SettingsAction.UpdateSecondName -> { updateSecondName(action.value) }
            is SettingsAction.UpdateTitle -> { updateTitle(action.value) }
            is SettingsAction.UpdateSpecialization -> { updateSpecialization(action.value) }
            SettingsAction.OnDoctorProfileOpened -> { loadSpecialization() }
            SettingsAction.OnLogoutClicked -> { logout() }
            SettingsAction.ShowLogoutConfirmationDialog -> {
                _uiState.update {
                    it.copy(
                        showLogoutConfirmation = true
                    )
                }
            }
            SettingsAction.HideLogoutConfirmationDialog -> {
                _uiState.update {
                    it.copy(
                        showLogoutConfirmation = false
                    )
                }
            }
            else -> {}
        }
    }

    private fun observeAuthData() {
        sessionStorage
            .observeAuthData()
            .onEach { authData ->
                authData?.user?.let { user ->
                    _uiState.update {
                        it.copy(
                            user = user,
                            form = ProfileForm(
                                firstName = user.firstName,
                                lastName = user.lastName,
                                email = user.email,
                                phone = user.phone,
                                title = user.title,
                                address = user.address,
                                emergencyContactName = user.emergencyContactName,
                                emergencyContactPhone = user.emergencyContactPhone,
                            )
                        )
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    private fun updateEmergencyContactName(value: String) {
        _uiState.update { it.copy(form = it.form.copy(emergencyContactName = value)) }
    }

    private fun updateEmergencyContactPhone(value: String) {
        _uiState.update { it.copy(form = it.form.copy(emergencyContactPhone = value)) }
    }

    private fun updatePhone(value: String) {
        _uiState.update { it.copy(form = it.form.copy(phone = value)) }
    }

    private fun updateSecondName(value: String) {
        _uiState.update { it.copy(form = it.form.copy(lastName = value)) }
    }

    private fun updateTitle(value: String) {
        _uiState.update { it.copy(form = it.form.copy(title = value)) }
    }

    private fun updateFirstName(value: String) {
        _uiState.update { it.copy(form = it.form.copy(firstName = value)) }
    }

    private fun updateAddress(value: String) {
        _uiState.update { it.copy(form = it.form.copy(address = value)) }
    }

    private fun updateSpecialization(value: Specialization) {
        _uiState.update { it.copy(selectedSpecialization = value) }
    }

    private fun loadSpecialization() {
        if (specializationJob?.isActive == true || _uiState.value.specializations.isNotEmpty()) return
        specializationJob = viewModelScope.launch {
            scheduleService
                .getMySchedule()
                .onSuccess { schedule ->
                    specializationService
                        .getAll()
                        .onSuccess { response ->
                            _uiState.update {
                                it.copy(
                                    specializations = response.data,
                                    savedSpecialization = schedule.data.doctor.specialization,
                                    selectedSpecialization = schedule.data.doctor.specialization
                                )
                            }
                        }
                        .onFailure { error ->
                            SnackbarController.sendEvent(SnackbarEvent(error = error))
                        }
                }
                .onFailure { error ->
                    SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private suspend fun saveSpecialization(): DataError.Remote? {
        val selected = _uiState.value.selectedSpecialization ?: return null
        if (selected == _uiState.value.savedSpecialization) return null
        var failure: DataError.Remote? = null
        doctorService
            .setMySpecialization(selected.id)
            .onSuccess {
                _uiState.update { it.copy(savedSpecialization = selected) }
            }
            .onFailure { error -> failure = error }
        return failure
    }

    private fun logout() {
        viewModelScope.launch {
            _uiState.update { it.copy(
                isLoading = true,
                showLogoutConfirmation = false
            ) }
            // Must run while the access token is still valid; a failure doesn't block logout
            // (PushTokenManager also deletes the token locally once the session is cleared).
            pushTokenManager.unregisterFromBackend()
            authService
                .logout()
                .onSuccess { response ->
                    sessionStorage.clearAuthData()
                    pinStorage.clearPin()
                    SnackbarController.sendEvent(
                        event = SnackbarEvent(
                            message = response.message
                        )
                    )
                    eventChannel.send(SettingsScreenEvent.OnLogoutSuccess)
                }
                .onFailure {  dataErrorRemote ->
                    _uiState.update { it.copy(
                        isLoading = false
                    ) }
                    sessionStorage.clearAuthData()
                    pinStorage.clearPin()
                    eventChannel.send(SettingsScreenEvent.OnLogoutSuccess)
                }
        }
    }

    private fun saveData() {
        viewModelScope.launch {
            val current = sessionStorage.observeAuthData().firstOrNull()
            _uiState.update { it.copy(
                isLoading = true
            ) }
            settingsService
                .updateUserData(_uiState.value.form)
                .onSuccess { response ->
                    current?.let { authData ->
                        val updated = authData.copy(
                            user = response.data
                        )
                        sessionStorage.setAuthData(authData = updated.toAuthDataDto())
                        val specializationError = saveSpecialization()
                        _uiState.update { it.copy(
                            isLoading = false
                        ) }
                        SnackbarController.sendEvent(
                            event = if (specializationError != null) {
                                SnackbarEvent(error = specializationError)
                            } else {
                                SnackbarEvent(message = response.message)
                            }
                        )
                    }
                }.onFailure { dataErrorRemote ->
                    _uiState.update { it.copy(
                        isLoading = false
                    ) }
                    SnackbarController.sendEvent(
                        event = SnackbarEvent(
                            error = dataErrorRemote
                        )
                    )
                }
        }
    }

}