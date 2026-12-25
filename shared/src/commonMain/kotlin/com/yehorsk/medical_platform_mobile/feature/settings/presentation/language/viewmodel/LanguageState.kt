package com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel

import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage

data class LanguageState(
    val selectedLanguage: AppLanguage = AppLanguage.SYSTEM
)
