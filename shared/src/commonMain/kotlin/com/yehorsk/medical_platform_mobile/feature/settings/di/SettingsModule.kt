package com.yehorsk.medical_platform_mobile.feature.settings.di

import com.yehorsk.medical_platform_mobile.feature.settings.data.DeviceSessionServiceImpl
import com.yehorsk.medical_platform_mobile.feature.settings.domain.DeviceSessionService
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.devices.viewmodel.DevicesViewModel
import com.yehorsk.medical_platform_mobile.feature.settings.data.AccountActivityServiceImpl
import com.yehorsk.medical_platform_mobile.feature.settings.data.SettingsServiceImpl
import com.yehorsk.medical_platform_mobile.feature.settings.domain.AccountActivityService
import com.yehorsk.medical_platform_mobile.feature.settings.domain.SettingsService
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.account_activity.viewmodel.AccountActivityViewModel
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.doctor_schedule.viewmodel.DoctorScheduleViewModel
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.update_password.viewmodel.UpdatePasswordViewModel
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.viewmodel.SettingsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module
import com.yehorsk.medical_platform_mobile.feature.settings.presentation.language.viewmodel.LanguageViewModel

val settingsModule = module {
    viewModelOf(::SettingsViewModel)
    viewModelOf(::UpdatePasswordViewModel)
    viewModelOf(::DoctorScheduleViewModel)
    viewModelOf(::AccountActivityViewModel)
    viewModelOf(::DevicesViewModel)
    viewModelOf(::LanguageViewModel)
    singleOf(::SettingsServiceImpl) bind SettingsService::class
    singleOf(::AccountActivityServiceImpl) bind AccountActivityService::class
    singleOf(::DeviceSessionServiceImpl) bind DeviceSessionService::class
}