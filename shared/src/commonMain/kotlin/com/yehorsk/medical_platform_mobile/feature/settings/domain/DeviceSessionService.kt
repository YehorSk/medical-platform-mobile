package com.yehorsk.medical_platform_mobile.feature.settings.domain

import com.yehorsk.medical_platform_mobile.core.data.network.dto.response.ApiResponseDto
import com.yehorsk.medical_platform_mobile.core.util.DataError
import com.yehorsk.medical_platform_mobile.core.util.Result
import com.yehorsk.medical_platform_mobile.feature.settings.domain.model.DeviceSession

interface DeviceSessionService {

    suspend fun getSessions(): Result<List<DeviceSession>, DataError.Remote>

    suspend fun endSession(id: String): Result<ApiResponseDto, DataError.Remote>

    suspend fun endOtherSessions(): Result<ApiResponseDto, DataError.Remote>

}
