package com.yehorsk.medical_platform_mobile.feature.settings.data.mappers

import com.yehorsk.medical_platform_mobile.core.data.mappers.toInstantOrNull
import com.yehorsk.medical_platform_mobile.feature.settings.data.dto.DeviceSessionDto
import com.yehorsk.medical_platform_mobile.feature.settings.domain.model.DeviceSession

fun DeviceSessionDto.toDomain(): DeviceSession =
    DeviceSession(
        id = id,
        deviceName = deviceName?.takeIf { it.isNotBlank() },
        signedInAt = signedInAt.toInstantOrNull(),
        lastActiveAt = lastActiveAt.toInstantOrNull(),
        isCurrent = current
    )
