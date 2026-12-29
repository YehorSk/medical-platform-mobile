package com.yehorsk.medical_platform_mobile.core.di

import com.yehorsk.medical_platform_mobile.core.data.database.LocalDatabaseCleaner
import com.yehorsk.medical_platform_mobile.core.data.database.getRoomDatabase
import com.yehorsk.medical_platform_mobile.core.data.datastore.DeviceIdDataStore
import com.yehorsk.medical_platform_mobile.core.data.datastore.PinDataStore
import com.yehorsk.medical_platform_mobile.core.data.datastore.SessionDataStore
import com.yehorsk.medical_platform_mobile.core.data.datastore.SettingsDataStore
import com.yehorsk.medical_platform_mobile.core.data.lifecycle.AppLockManager
import com.yehorsk.medical_platform_mobile.core.data.logger.KermitLogger
import com.yehorsk.medical_platform_mobile.core.data.network.ConnectionRetryHandler
import com.yehorsk.medical_platform_mobile.core.data.network.KtorWebSocketConnector
import com.yehorsk.medical_platform_mobile.core.data.network.service.DeviceTokenServiceImpl
import com.yehorsk.medical_platform_mobile.core.data.network.service.DoctorServiceImpl
import com.yehorsk.medical_platform_mobile.core.data.push.PendingPushNavigation
import com.yehorsk.medical_platform_mobile.core.data.push.PushTokenManager
import com.yehorsk.medical_platform_mobile.core.data.session.SessionManager
import com.yehorsk.medical_platform_mobile.core.domain.service.DeviceTokenService
import com.yehorsk.medical_platform_mobile.core.data.network.service.ScheduleServiceImpl
import com.yehorsk.medical_platform_mobile.core.data.network.service.SpecializationServiceImpl
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.core.domain.repository.DeviceIdStorage
import com.yehorsk.medical_platform_mobile.core.domain.repository.PinStorage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.core.domain.repository.SettingsStorage
import com.yehorsk.medical_platform_mobile.core.domain.service.DoctorService
import com.yehorsk.medical_platform_mobile.core.domain.service.ScheduleService
import com.yehorsk.medical_platform_mobile.core.domain.service.SpecializationService
import com.yehorsk.medical_platform_mobile.core.util.AuthEventManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import org.koin.core.module.Module
import org.koin.core.module.dsl.createdAtStart
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

expect val platformCoreDataModule: Module

val coreDataModule = module {
    includes(platformCoreDataModule)
    single {
        CoroutineScope(SupervisorJob() + Dispatchers.Default)
    }
    single {
        Json {
            ignoreUnknownKeys = true
        }
    }
    singleOf(::SessionDataStore) bind SessionStorage::class
    singleOf(::PinDataStore) bind PinStorage::class
    singleOf(::DeviceIdDataStore) bind DeviceIdStorage::class
    singleOf(::AppLockManager)
    singleOf(::KtorWebSocketConnector)
    singleOf(::ConnectionRetryHandler)
    singleOf(::SettingsDataStore) bind SettingsStorage::class
    singleOf(::SpecializationServiceImpl) bind SpecializationService::class
    singleOf(::ScheduleServiceImpl) bind ScheduleService::class
    singleOf(::DoctorServiceImpl) bind DoctorService::class
    singleOf(::DeviceTokenServiceImpl) bind DeviceTokenService::class
    singleOf(::PushTokenManager) { createdAtStart() }
    singleOf(::PendingPushNavigation)
    single<MainLogger> { KermitLogger }
    singleOf(::AuthEventManager)
    single { getRoomDatabase(get()) }
    singleOf(::LocalDatabaseCleaner)
    singleOf(::SessionManager)
}