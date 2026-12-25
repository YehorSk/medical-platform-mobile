package com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage

sealed interface LanguageAction {

    data class OnLanguageSelected(val language: AppLanguage): LanguageAction

    data class OnAccountLanguageSelected(val language: AppLanguage): LanguageAction

    data object OnGoBackClicked: LanguageAction

}
