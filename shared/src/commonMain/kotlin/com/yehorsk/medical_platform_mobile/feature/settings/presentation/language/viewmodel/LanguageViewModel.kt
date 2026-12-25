package com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SettingsStorage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LanguageViewModel(
    private val settingsStorage: SettingsStorage
): ViewModel() {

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
            LanguageAction.OnGoBackClicked -> Unit
        }
    }

    private fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsStorage.setLanguage(language)
        }
    }

}
