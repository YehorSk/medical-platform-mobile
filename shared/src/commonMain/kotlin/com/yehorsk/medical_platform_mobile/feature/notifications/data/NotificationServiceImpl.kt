package com.yehorsk.medical_platform_mobile.feature.notifications.data

import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseWithData
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.PagedResponseDto
import com.yehorsk.medical_platform_mobile.core.data.network.get
import com.yehorsk.medical_platform_mobile.core.data.network.post
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.EmptyResult
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.core.util.map
import com.yehorsk.medical_platform_mobile.feature.notifications.data.dto.NotificationDto
import com.yehorsk.medical_platform_mobile.feature.notifications.data.mappers.toNotificationOrNull
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.NotificationService
import com.yehorsk.medical_platform_mobile.feature.notifications.domain.model.Notification
import io.ktor.client.HttpClient
import io.ktor.http.encodeURLPathPart

class NotificationServiceImpl(
    private val httpClient: HttpClient
) : NotificationService {

    override suspend fun getMyNotifications(page: Int, size: Int): Result<PagedResponseDto<Notification>, DataError.Remote> {
        return httpClient.get<ApiResponseWithData<PagedResponseDto<NotificationDto>>>(
            route = "/notifications",
            queryParams = mapOf(
                "page" to page,
                "size" to size
            )
        ).map { response ->
            val data = response.data
            PagedResponseDto(
                content = data.content.mapNotNull { it.toNotificationOrNull() },
                page = data.page,
                size = data.size,
                hasNext = data.hasNext,
                totalElements = data.totalElements,
                totalPages = data.totalPages
            )
        }
    }

    override suspend fun markRead(id: String): EmptyResult<DataError.Remote> {
        return httpClient.post<Unit, ApiResponseDto>(
            route = "/notifications/${id.encodeURLPathPart()}/read",
            body = Unit
        ).map { }
    }

    override suspend fun markAllRead(): EmptyResult<DataError.Remote> {
        return httpClient.post<Unit, ApiResponseDto>(
            route = "/notifications/read-all",
            body = Unit
        ).map { }
    }
}
