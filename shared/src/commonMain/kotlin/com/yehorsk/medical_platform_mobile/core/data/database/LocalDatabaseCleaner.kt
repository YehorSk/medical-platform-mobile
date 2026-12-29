package com.yehorsk.medical_platform_mobile.core.data.database

import androidx.sqlite.SQLiteException
import com.yehorsk.medical_platform_mobile.core.domain.logging.MainLogger
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationDao

class LocalDatabaseCleaner(
    private val notificationDao: NotificationDao,
    private val logger: MainLogger
) {
    suspend fun clear() {
        try {
            notificationDao.deleteAll()
        } catch (e: SQLiteException) {
            logger.error("Clearing the local database failed", e)
        }
    }
}
