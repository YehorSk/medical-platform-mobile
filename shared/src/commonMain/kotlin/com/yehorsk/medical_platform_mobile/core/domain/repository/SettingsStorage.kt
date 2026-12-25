package com.yehorsk.medical_platform_mobile.core.domain.repository

import kotlinx.coroutines.flow.Flow
import com.yehorsk.medical_platform_mobile.core.domain.model.AppLanguage

interface SettingsStorage {

    fun observeLanguage(): Flow<AppLanguage>

    suspend fun setLanguage(language: AppLanguage)

    fun isLightTheme(): Flow<Boolean>

    suspend fun setTheme(theme: Boolean)

}