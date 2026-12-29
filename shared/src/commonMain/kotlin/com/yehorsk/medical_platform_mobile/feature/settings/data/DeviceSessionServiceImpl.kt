package com.yehorsk.medical_platform_mobile.feature.settings.data

import com.yehorsk.medical_platform_mobile.core.data.network.delete
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseDto
import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseWithData
import com.yehorsk.medical_platform_mobile.core.data.network.get
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.core.util.map
import com.yehorsk.medical_platform_mobile.feature.settings.data.dto.DeviceSessionDto
import com.yehorsk.medical_platform_mobile.feature.settings.data.mappers.toDomain
import com.yehorsk.medical_platform_mobile.feature.settings.domain.DeviceSessionService
import com.yehorsk.medical_platform_mobile.feature.settings.domain.model.DeviceSession
import io.ktor.client.HttpClient
import io.ktor.http.encodeURLPathPart

class DeviceSessionServiceImpl(
    private val httpClient: HttpClient
) : DeviceSessionService {

    override suspend fun getSessions(): Result<List<DeviceSession>, DataError.Remote> {
        return httpClient.get<ApiResponseWithData<List<DeviceSessionDto>>>(
            route = "/auth/sessions"
        ).map { response -> response.data.map { it.toDomain() } }
    }

    override suspend fun endSession(id: String): Result<ApiResponseDto, DataError.Remote> {
        return httpClient.delete<ApiResponseDto>(
            route = "/auth/sessions/${id.encodeURLPathPart()}"
        )
    }

    override suspend fun endOtherSessions(): Result<ApiResponseDto, DataError.Remote> {
        return httpClient.delete<ApiResponseDto>(
            route = "/auth/sessions"
        )
    }
}
