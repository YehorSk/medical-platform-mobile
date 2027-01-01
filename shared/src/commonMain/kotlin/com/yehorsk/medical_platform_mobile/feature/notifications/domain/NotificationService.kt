package com.yehorsk.medical_platform_mobile.feature.notifications.domain

import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.PagedResponseDto
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.EmptyResult
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.Notification

interface NotificationService {
    suspend fun getMyNotifications(page: Int, size: Int): Result<PagedResponseDto<Notification>, DataError.Remote>
    suspend fun markRead(id: String): EmptyResult<DataError.Remote>
    suspend fun markAllRead(): EmptyResult<DataError.Remote>
}
