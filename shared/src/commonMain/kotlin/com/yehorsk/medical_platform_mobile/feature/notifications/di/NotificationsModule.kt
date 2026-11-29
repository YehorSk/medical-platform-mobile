package com.yehorsk.medical_platform_mobile.feature.notifications.di

import com.yehorsk.medical_platform_mobile.core.data.database.AppDatabase
import com.yehorsk.medical_platform_mobile.feature.notifications.data.NotificationServiceImpl
import com.yehorsk.medical_platform_mobile.feature.notifications.data.OfflineFirstNotificationRepository
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationRepository
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationService
import com.yehorsk.medical_platform_mobile.feature.notifications.presentation.notifications.viewmodel.NotificationsViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val notificationsModule = module {
    single { get<AppDatabase>().notificationDao() }
    singleOf(::NotificationServiceImpl) bind NotificationService::class
    singleOf(::OfflineFirstNotificationRepository) bind NotificationRepository::class
    viewModelOf(::NotificationsViewModel)
}
