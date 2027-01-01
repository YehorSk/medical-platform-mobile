package com.yehorsk.medical_platform_mobile.feature.notifications.data

import androidx.sqlite.SQLiteException
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.EmptyResult
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.core.util.map
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationDao
import com.yehorsk.medical_platform_mobile.feature.notifications.data.local.NotificationEntity
import com.yehorsk.medical_platform_mobile.feature.notifications.data.mappers.toEntity
import com.yehorsk.medical_platform_mobile.feature.notifications.data.mappers.toNotification
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationRepository
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationService
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.Notification
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.NotificationType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineFirstNotificationRepository(
    private val dao: NotificationDao,
    private val service: NotificationService
) : NotificationRepository {

    override fun observeNotifications(): Flow<List<Notification>> =
        dao.observeAll().map { entities -> entities.map { it.toNotification() } }

    override fun observeUnreadCount(): Flow<Int> = dao.observeUnreadCount()

    override fun observeUnreadMessageCount(): Flow<Int> =
        dao.observeUnreadCountByType(NotificationType.NEW_MESSAGE.name)

    override suspend fun save(notification: Notification): EmptyResult<DataError.Local> =
        safeDbCall { dao.upsertAll(listOf(notification.toEntity())) }

    override suspend fun refresh(): EmptyResult<DataError> = loadPage(0).map { }

    override suspend fun refreshNewest(): EmptyResult<DataError> =
        fetchPage(0) { notifications, hasNext ->
            if (hasNext) dao.replaceNewest(notifications) else dao.replaceAll(notifications)
        }.map { }

    override suspend fun loadPage(page: Int): Result<Boolean, DataError> =
        fetchPage(page) { notifications, _ ->
            if (page == 0) dao.replaceAll(notifications) else dao.upsertAll(notifications)
        }

    override suspend fun markAsRead(id: String): EmptyResult<DataError> {
        return when (val remote = service.markRead(id)) {
            is Result.Failure -> remote
            is Result.Success -> safeDbCall { dao.markAsRead(id) }
        }
    }

    override suspend fun markAllAsRead(): EmptyResult<DataError> {
        return when (val remote = service.markAllRead()) {
            is Result.Failure -> remote
            is Result.Success -> safeDbCall { dao.markAllAsRead() }
        }
    }

    override suspend fun markConversationAsRead(conversationId: String): EmptyResult<DataError> {
        val ids = try {
            dao.getUnreadIds(NotificationType.NEW_MESSAGE.name, conversationId)
        } catch (e: SQLiteException) {
            return Result.Failure(DataError.Local.UNKNOWN)
        }
        ids.forEach { id ->
            val result = markAsRead(id)
            if (result is Result.Failure) return result
        }
        return Result.Success(Unit)
    }

    private suspend fun fetchPage(
        page: Int,
        store: suspend (List<NotificationEntity>, hasNext: Boolean) -> Unit
    ): Result<Boolean, DataError> =
        when (val remote = service.getMyNotifications(page, PAGE_SIZE)) {
            is Result.Failure -> remote
            is Result.Success -> safeDbCall {
                store(remote.data.content.map { it.toEntity() }, remote.data.hasNext)
            }.map { remote.data.hasNext }
        }

    private suspend fun safeDbCall(block: suspend () -> Any): EmptyResult<DataError.Local> {
        return try {
            block()
            Result.Success(Unit)
        } catch (e: SQLiteException) {
            val error = if (e.message?.contains("SQLITE_FULL") == true) {
                DataError.Local.DISK_FULL
            } else {
                DataError.Local.UNKNOWN
            }
            Result.Failure(error)
        }
    }

    private companion object {
        const val PAGE_SIZE = 50
    }
}
