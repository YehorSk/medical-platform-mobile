package com.yehorsk.medical_platform_mobile.feature.settings.domain.model

import kotlin.time.Instant

data class DeviceSession(
    val id: String,
    val deviceName: String?,
    val signedInAt: Instant?,
    val lastActiveAt: Instant?,
    val isCurrent: Boolean
)
