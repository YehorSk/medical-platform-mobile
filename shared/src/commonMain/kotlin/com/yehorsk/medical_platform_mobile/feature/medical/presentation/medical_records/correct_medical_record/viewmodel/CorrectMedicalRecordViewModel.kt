package com.yehorsk.medical_platform_mobile.feature.medical.presentation.medical_records.correct_medical_record.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.core.util.onSuccess
import com.yehorsk.medical_platform_mobile.core.util.toUiText
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordCorrection
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordDetails
import com.yehorsk.medical_platform_mobile.feature.medical.domain.models.MedicalRecordLimits
import com.yehorsk.medical_platform_mobile.feature.medical.domain.service.MedicalRecordService
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.initialRegion
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.isLongerThan
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.recordFormError
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toBodyPartSelection
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toHitRegions
import com.yehorsk.medical_platform_mobile.feature.medical.presentation.common.toggled
import com.yehorsk.medical_platform_mobile.util.UiText
import com.yehorsk.medical_platform_mobile.util.getGender
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import medicalplatformmobile.shared.generated.resources.UiRes
import medicalplatformmobile.shared.generated.resources.record_error_reason_required
import medicalplatformmobile.shared.generated.resources.record_error_text_too_long

class CorrectMedicalRecordViewModel(
    private val medicalRecordService: MedicalRecordService,
    private val mainLogger: MainLogger,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val recordId = savedStateHandle.get<String>("recordId")
        ?.takeIf { it.isNotBlank() }
        ?: throw IllegalStateException("Medical record id is missing")

    private val eventChannel = Channel<CorrectRecordEvent>()
    val events = eventChannel.receiveAsFlow()

    private val _uiState = MutableStateFlow(
        CorrectRecordState(patientGender = getGender(savedStateHandle.get<String>("patientGender")))
    )
    val uiState = _uiState.asStateFlow()

    init {
        loadRecord()
    }

    fun onAction(action: CorrectRecordAction) {
        when (action) {
            CorrectRecordAction.OnGoBackClicked -> {}
            CorrectRecordAction.OnRetryClicked -> loadRecord()
            is CorrectRecordAction.OnShowAnatomyChanged -> _uiState.update { it.copy(showAnatomy = action.value) }
            is CorrectRecordAction.OnRegionSelected -> _uiState.update { it.copy(selectedRegion = action.region) }
            is CorrectRecordAction.OnBodyPartSelected -> updateForm {
                it.copy(bodyParts = it.bodyParts.toggled(action.part))
            }
            is CorrectRecordAction.OnTypeSelected -> updateForm { it.copy(type = action.type) }
            is CorrectRecordAction.OnTitleChanged -> updateForm { it.copy(title = action.value) }
            is CorrectRecordAction.OnDiagnosisChanged -> updateForm { it.copy(diagnosis = action.value) }
            is CorrectRecordAction.OnDescriptionChanged -> updateForm { it.copy(description = action.value) }
            is CorrectRecordAction.OnRecommendationsChanged -> updateForm { it.copy(recommendations = action.value) }
            is CorrectRecordAction.OnReasonChanged -> _uiState.update {
                if (it.isSubmitting) it else it.copy(reason = action.value)
            }
            CorrectRecordAction.OnSaveClicked -> saveCorrection()
            CorrectRecordAction.OnLoadLatestClicked -> {
                _uiState.update { it.copy(showConflictDialog = false) }
                loadRecord()
            }
            CorrectRecordAction.OnKeepTextClicked -> _uiState.update { it.copy(showConflictDialog = false) }
        }
    }

    private fun updateForm(transform: (CorrectRecordForm) -> CorrectRecordForm) {
        _uiState.update { state ->
            if (state.isSubmitting) state else state.copy(form = state.form?.let(transform))
        }
    }

    private fun loadRecord() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            medicalRecordService
                .getMedicalRecord(recordId)
                .onSuccess { record ->
                    val form = record.toForm()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            form = form,
                            savedForm = form,
                            patientGender = record.patientGender ?: it.patientGender,
                            selectedRegion = record.bodyParts.initialRegion()
                        )
                    }
                }
                .onFailure { error ->
                    mainLogger.debug("Medical record correction load error: $error")
                    _uiState.update { it.copy(isLoading = false, loadError = error.toUiText()) }
                    if (_uiState.value.form != null) SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }

    private fun validate(form: CorrectRecordForm, reason: String): UiText? =
        recordFormError(form.title, form.diagnosis, form.description, form.recommendations, form.bodyParts)
            ?: when {
                reason.isBlank() -> UiText.Resource(UiRes.string.record_error_reason_required)
                reason.isLongerThan(MedicalRecordLimits.REASON) ->
                    UiText.Resource(UiRes.string.record_error_text_too_long)
                else -> null
            }

    private fun saveCorrection() {
        val state = _uiState.value
        val form = state.form ?: return
        if (state.isSubmitting || state.isLoading) return
        validate(form, state.reason)?.let { error ->
            viewModelScope.launch { SnackbarController.sendEvent(SnackbarEvent(message = error.asStringAsync())) }
            return
        }
        _uiState.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            medicalRecordService
                .correctMedicalRecord(recordId, form.toCorrection(state.reason))
                .onSuccess { message ->
                    eventChannel.send(CorrectRecordEvent.RecordCorrected)
                    if (message.isNotBlank()) SnackbarController.sendEvent(SnackbarEvent(message = message))
                }
                .onFailure { error ->
                    mainLogger.debug("Medical record correction error: $error")
                    val isConflict = error == DataError.Remote.Status.MEDICAL_RECORD_VERSION_CONFLICT
                    _uiState.update { it.copy(isSubmitting = false, showConflictDialog = isConflict) }
                    if (!isConflict) SnackbarController.sendEvent(SnackbarEvent(error = error))
                }
        }
    }
}

private fun MedicalRecordDetails.toForm() = CorrectRecordForm(
    version = version,
    type = type,
    title = title,
    diagnosis = diagnosis,
    description = description,
    recommendations = recommendations,
    bodyParts = bodyParts.toHitRegions()
)

internal fun CorrectRecordForm.toCorrection(reason: String) = MedicalRecordCorrection(
    title = title,
    type = type,
    diagnosis = diagnosis,
    description = description,
    recommendations = recommendations,
    bodyParts = bodyParts.map { it.toBodyPartSelection() }.toSet(),
    reason = reason,
    expectedVersion = version
)
