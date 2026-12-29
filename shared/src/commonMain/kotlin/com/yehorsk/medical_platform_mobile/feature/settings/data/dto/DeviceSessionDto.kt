package com.yehorsk.medical_platform_mobile.feature.settings.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class DeviceSessionDto(
    val id: String,
    val deviceName: String? = null,
    val signedInAt: String,
    val lastActiveAt: String,
    val current: Boolean
)
