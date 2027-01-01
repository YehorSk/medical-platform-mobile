package com.yehorsk.medical_platform_mobile.feature.notifications.domain

import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.EmptyResult
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.Notification
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    fun observeNotifications(): Flow<List<Notification>>
    fun observeUnreadCount(): Flow<Int>
    fun observeUnreadMessageCount(): Flow<Int>
    suspend fun save(notification: Notification): EmptyResult<DataError.Local>
    suspend fun refresh(): EmptyResult<DataError>
    suspend fun refreshNewest(): EmptyResult<DataError>
    suspend fun loadPage(page: Int): Result<Boolean, DataError>
    suspend fun markAsRead(id: String): EmptyResult<DataError>
    suspend fun markAllAsRead(): EmptyResult<DataError>
    suspend fun markConversationAsRead(conversationId: String): EmptyResult<DataError>
}
