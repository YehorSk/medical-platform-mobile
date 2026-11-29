package com.yehorsk.medical_platform_mobile.core.data.database

import com.yehorsk.medical_platform_mobile.core.domain.repository.SessionStorage
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach

class LocalDatabaseCleaner(
    sessionStorage: SessionStorage,
    private val notificationDao: NotificationDao,
    applicationScope: CoroutineScope
) {
    private var previousUserId: String? = null

    init {
        sessionStorage
            .observeAuthData()
            .map { it?.user?.id }
            .distinctUntilChanged()
            .onEach { userId ->
                if (userId == null && previousUserId != null) {
                    notificationDao.deleteAll()
                }
                previousUserId = userId
            }
            .launchIn(applicationScope)
    }
}
