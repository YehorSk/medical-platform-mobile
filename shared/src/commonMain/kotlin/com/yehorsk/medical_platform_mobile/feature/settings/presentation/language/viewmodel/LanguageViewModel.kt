package com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SettingsStorage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.yehorsk.medical_platform_mobile.core.ui.locale.toUserLang
import com.yehorsk.medical_platform_mobile.core.util.SnackbarController
import com.yehorsk.medical_platform_mobile.core.util.SnackbarEvent
import com.yehorsk.medical_platform_mobile.core.util.onFailure
import com.yehorsk.medical_platform_mobile.feature.settings.domain.SettingsService
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class LanguageViewModel(
    private val settingsStorage: SettingsStorage,
    private val settingsService: SettingsService
): ViewModel() {

    private val accountUpdateMutex = Mutex()

    val uiState = settingsStorage
        .observeLanguage()
        .map { LanguageState(selectedLanguage = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = LanguageState()
        )

    fun onAction(action: LanguageAction) {
        when (action) {
            is LanguageAction.OnLanguageSelected -> setLanguage(action.language)
            is LanguageAction.OnAccountLanguageSelected -> setAccountLanguage(action.language)
            LanguageAction.OnGoBackClicked -> Unit
        }
    }

    private fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsStorage.setLanguage(language)
        }
    }

    private fun setAccountLanguage(language: AppLanguage) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                settingsStorage.setLanguage(language)
                accountUpdateMutex
                    .withLock { settingsService.updateLanguage(language.toUserLang()) }
                    .onFailure { error ->
                        SnackbarController.sendEvent(SnackbarEvent(error = error))
                    }
            }
        }
    }

}
