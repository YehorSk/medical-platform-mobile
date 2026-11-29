package com.yehorsk.medical_platform_mobile.feature.notifications.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class NotificationDto(
    val id: String,
    val type: String,
    val referenceId: String,
    val createdAt: String,
    val read: Boolean
)
